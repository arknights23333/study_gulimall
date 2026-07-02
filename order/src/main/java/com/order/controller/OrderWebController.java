package com.order.controller;

import com.common.utils.R;
import com.order.feign.WmsFeignService;
import com.order.service.OrderService;
import com.order.vo.OrderConfirmVo;
import com.order.vo.OrderSubmitVo;
import com.order.vo.SubmitOrderResponseVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.concurrent.ExecutionException;

/**
 * 订单页面跳转 Controller
 * 购物车 → 结算页(confirm) → 收银页(pay) → 订单详情(detail)
 */
@Controller
public class OrderWebController {

    @Autowired
    OrderService orderService;

    @Autowired
    WmsFeignService wmsFeignService;

    /**
     * 去结算 —— 跳转到订单确认页
     * 来源：购物车点击"去结算"
     */
    @GetMapping("/toTrade")
    public String toTrade(Model model, HttpServletRequest request) throws ExecutionException, InterruptedException {
        OrderConfirmVo confirmVo = orderService.confirmOrder();
        model.addAttribute("orderConfirmData", confirmVo);
        return "confirm";
    }

    /**
     * 结算页（确认订单）
     */
    @GetMapping("/confirm.html")
    public String confirmPage() {
        return "confirm";
    }

    /**
     * 收银页（支付页）
     * 来源：结算页点击"提交订单"
     */
    @GetMapping("/pay.html")
    public String payPage() {
        return "pay";
    }

    /**
     * 订单详情页（等待付款）
     * 来源：支付页/我的订单
     */
    @GetMapping("/detail.html")
    public String detailPage() {
        return "detail";
    }

    /**
     * 订单列表页
     * 来源：我的订单
     */
    @GetMapping("/list.html")
    public String listPage() {
        return "list";
    }

    /**
     * 查询运费（AJAX 接口）
     */
    @ResponseBody
    @GetMapping("/fare")
    public R getFare(@RequestParam("addrId") Long addrId) {
        R fare = wmsFeignService.getFare(addrId);
        return fare;
    }

    @PostMapping("/submitOrder")
    public String submitOrder(OrderSubmitVo vo) {
        //下单 建立订单 验证令牌  验证价格 锁库存
        SubmitOrderResponseVo submitOrderResponseVo = orderService.submitOrder(vo);
        if (submitOrderResponseVo.getCode() ==0) {
            //下单成功来到支付选择页
            return "pay";
        } else {
            return "redirect :http://order.gulimall.com/toTrade";
        }
    }
}