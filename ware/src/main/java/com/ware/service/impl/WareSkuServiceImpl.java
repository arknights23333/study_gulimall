package com.ware.service.impl;

import lombok.Data;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.common.to.SkuHasStockVo;
import com.common.to.StockDetailTo;
import com.common.to.StockLockedTo;
import com.common.utils.R;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.utils.PageUtils;
import com.common.utils.Query;

import com.ware.entity.WareOrderTaskDetailEntity;
import com.ware.entity.WareOrderTaskEntity;
import com.ware.entity.WareSkuEntity;
import com.ware.service.WareOrderTaskDetailService;
import com.ware.service.WareOrderTaskService;
import com.ware.service.WareSkuService;
import com.ware.dao.WareSkuDao;
import com.ware.feign.OrderFeignService;
import com.ware.vo.WareSkuLockVo;
import com.ware.vo.OrderItemVo;
import com.ware.exception.NoStockException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;


@Service("wareSkuService")
public class WareSkuServiceImpl extends ServiceImpl<WareSkuDao, WareSkuEntity> implements WareSkuService {

    /**
     * 库存解锁的场景
     *
     * 1) 下订单成功，订单过期没有支付被系统自动取消、被用户手动取消 → 都要解锁库存
     *
     * 2) 下订单成功，库存锁定成功，接下来的业务调用失败导致订单回滚。
     *    之前锁定的库存就要自动解锁。（MQ 延迟消息兜底）
     */

    @Autowired
    private WareSkuDao wareSkuDao;
    @Autowired
    RabbitTemplate rabbitTemplate;
    @Autowired
    private WareOrderTaskDetailService orderTaskDetailService;
    @Autowired
    private WareOrderTaskService orderTaskService;
    @Autowired
    private OrderFeignService orderFeignService;
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        QueryWrapper<WareSkuEntity> wrapper = new QueryWrapper<>();

        String skuId = (String) params.get("skuId");
        if (!StringUtils.isEmpty(skuId)) {
            wrapper.eq("sku_id", skuId);
        }

        String wareId = (String) params.get("wareId");
        if (!StringUtils.isEmpty(wareId)) {
            wrapper.eq("ware_id", wareId);
        }

        IPage<WareSkuEntity> page = this.page(
                new Query<WareSkuEntity>().getPage(params),
                wrapper
        );

        return new PageUtils(page);
    }

    @Override
    public List<SkuHasStockVo> getSkusHasStock(List<Long> skuIds) {
        List<SkuHasStockVo> collect = skuIds.stream().map(sku -> {
            SkuHasStockVo vo = new SkuHasStockVo();
            //查询当前sku的总库存量
            Long count = baseMapper.getSkuStock(sku);
            vo.setSkuId(sku);
            vo.setHasStock(count==null?false:count>0);
            return vo;
        }).collect(Collectors.toList());
        return collect;

    }
    @Transactional(rollbackFor=NoStockException.class)
    @Override
    public boolean orderLockStock(WareSkuLockVo vo) {


        //1、找到每个商品在哪个仓库都有库存
        List<OrderItemVo> locks = vo.getLocks();

        List<SkuWareHasStock> collect = locks.stream().map(item -> {
            SkuWareHasStock stock = new SkuWareHasStock();
            Long skuId = item.getSkuId();
            stock.setSkuId(skuId);
            stock.setSkuName(item.getTitle());
            stock.setNum(item.getCount());
            //查询这个商品在哪里有库存
            List<Long> wareIds = wareSkuDao.listWareIdHasSkuStock(skuId);
            stock.setWareIds(wareIds);
            return stock;
        }).collect(Collectors.toList());
        //2、锁定库存
        // 创建库存工作单
        WareOrderTaskEntity taskEntity = new WareOrderTaskEntity();
        taskEntity.setOrderSn(vo.getOrderSn());
        taskEntity.setTaskStatus(1); // 1=已锁定
        orderTaskService.save(taskEntity);

        for (SkuWareHasStock hasStock : collect) {
            boolean skuStocked = false;
            Long skuId = hasStock.getSkuId();
            List<Long> wareIds = hasStock.getWareIds();
            if (wareIds == null || wareIds.size() == 0) {
                //没有任何仓库有这个商品的库存
                throw new NoStockException(skuId);
            }

            for (Long wareId : wareIds) {
                //成功就返回1,否则就是0
                Long count = wareSkuDao.lockSkuStock(skuId, wareId, hasStock.getNum());
                if (count == 1) {
                    skuStocked = true;
                    //TODO 告诉MQ库存锁定成功
                    WareOrderTaskDetailEntity entity = new WareOrderTaskDetailEntity(
                            null,                        // id 自动生成
                            hasStock.getSkuId(),         // skuId
                            hasStock.getSkuName(),       // skuName
                            hasStock.getNum(),           // skuNum
                            taskEntity.getId(),          // taskId 关联任务单
                            wareId,                      // wareId 锁定到的仓库
                            1                            // lockStatus 1=已锁定
                    );
                    orderTaskDetailService.save(entity);

                    StockLockedTo lockedTo = new StockLockedTo();
                    lockedTo.setId(taskEntity.getId());
                    StockDetailTo stockDetailTo = new StockDetailTo();
                    BeanUtils.copyProperties(entity, stockDetailTo);
                    //只发id不行,防止回滚以后找不到数据
                    lockedTo.setDetail(stockDetailTo);
                    rabbitTemplate.convertAndSend("stock-event-exchange", "stock.locked", lockedTo);

                    break;
                } else {
                    //当前仓库锁失败,重试下一个仓库
                }
            }

            if (skuStocked == false) {
                //当前商品所有仓库都没有锁住
                throw new NoStockException(skuId);
            }
        }

        return true;
    }

    @Override
    public void unlockStock(StockLockedTo to) {
        Long id = to.getId();
        StockDetailTo detail = to.getDetail();
        Long detailId = detail.getId();

        // 1、查询数据库关于这个订单的锁定库存信息
        WareOrderTaskDetailEntity byId = orderTaskDetailService.getById(detailId);
        if (byId != null) {
            // 只有已锁定(1)才解锁，防止MQ重复投递导致重复解锁
            if (byId.getLockStatus() != 1) {
                return;
            }
            WareOrderTaskEntity taskEntity = orderTaskService.getById(id);
            String orderSn = taskEntity.getOrderSn();
            // 远程查询订单状态
            R r = orderFeignService.getOrderStatus(orderSn);
            if (r.getCode() == 0) {
                Integer status = (Integer) r.get("status");
                if (status == null || status == 4) {
                    // 订单不存在 / 已取消 → 解锁库存
                    releaseStockLock(detail, detailId);
                }
            } else {
                // 远程调用返回非0，不确定是订单真不存在还是网络问题，抛异常让消息重试
                throw new RuntimeException("远程服务失败");
            }
        }
    }

    /**
     * 执行库存解锁：MySQL 更新库存 + 更新明细状态为 已解锁
     */
    private void releaseStockLock(StockDetailTo detail, Long detailId) {
        wareSkuDao.unlockStock(detail.getSkuId(), detail.getWareId(), detail.getSkuNum());
        WareOrderTaskDetailEntity update = new WareOrderTaskDetailEntity();
        update.setId(detailId);
        update.setLockStatus(2);
        orderTaskDetailService.updateById(update);
    }

    @Data
    class SkuWareHasStock {
        private Long skuId;
        private String skuName;
        private Integer num;
        private List<Long> wareIds;
    }

}