package com.order.controller;

import com.common.exception.BizException;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
        // 检查是否有重定向过来的错误信息（来自 submitOrder 失败）
        if (model.containsAttribute("errorCode")) {
            model.addAttribute("submitErrorCode", model.asMap().get("errorCode"));
            model.addAttribute("submitErrorMsg", model.asMap().get("errorMsg"));
        }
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
    public String submitOrder(OrderSubmitVo vo, Model model, RedirectAttributes redirectAttributes) {
        //下单：创建订单、验证令牌、验证价格、锁库存
        SubmitOrderResponseVo responseVo = null;
        try {
            responseVo = orderService.submitOrder(vo);
        } catch (BizException e) {
            // 锁库存失败时 Service 抛 BizException 触发 @Transactional 回滚，此处捕获后走重定向
            System.out.println("订单提交失败（已回滚）: " + e.getMsg());
            redirectAttributes.addFlashAttribute("errorCode", 3);
            redirectAttributes.addFlashAttribute("errorMsg", e.getMsg());
            return "redirect:http://order.gulimall.com/toTrade";
        }
        //下单失败回到订单确认页重新确认订单信息
        System.out.println("订单提交的数据..." + vo);
        if (responseVo.getCode() == 0) {
            //下单成功来到支付选择页
            model.addAttribute("submitOrderResp", responseVo);
            return "pay";
        } else {
            // 携带错误信息，重定向到确认页
            // 0-成功  1-令牌验证失败  2-价格验证失败
            String msg;
            switch (responseVo.getCode()) {
                case 1: msg = "订单令牌已过期，请刷新后重试"; break;
                case 2: msg = "订单价格发生变化，请确认后重新提交"; break;
                default: msg = "下单失败，请重试";
            }
            redirectAttributes.addFlashAttribute("errorCode", responseVo.getCode());
            redirectAttributes.addFlashAttribute("errorMsg", msg);
            return "redirect:http://order.gulimall.com/toTrade";
        }
    }
}