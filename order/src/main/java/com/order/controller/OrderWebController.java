package com.order.controller;

import com.order.service.OrderService;
import com.order.vo.OrderConfirmVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 订单页面跳转 Controller
 * 购物车 → 结算页(confirm) → 收银页(pay) → 订单详情(detail)
 */
@Controller
public class OrderWebController {

    @Autowired
    OrderService orderService;

    /**
     * 去结算 —— 跳转到订单确认页
     * 来源：购物车点击"去结算"
     */
    @GetMapping("/toTrade")
    public String toTrade(Model model) {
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
}
