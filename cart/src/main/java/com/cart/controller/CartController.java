package com.cart.controller;

import com.cart.interceptor.CartInterceptor;
import com.cart.service.CartService;
import com.cart.to.UserInfoTo;
import com.cart.vo.CartItem;
import com.common.constant.AuthServerConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.util.concurrent.ExecutionException;

@Controller
public class CartController {
    @Autowired
    CartService cartService;
    /**
     * 购物车列表页
     *
     * 浏览器有一个 cookie: user-key，标识用户身份，一个月后过期。
     * 如果第一次使用购物车功能，会给一个临时的用户身份。
     * 浏览器以后保存，每次访问都会带上这个 cookie。
     *
     * 登录：session 有 loginUser
     * 没登录：按照 cookie 里的 user-key 来做
     * 第一次：如果没有临时用户，帮忙创建一个临时用户
     */
    @GetMapping("/cart.html")
    public String cartListPage(HttpSession session) {

        //1、快速得到用户信息,id,user-key
        UserInfoTo userInfoTo = CartInterceptor.threadLocal.get();
        System.out.println(userInfoTo);

        return "cartList";
    }

    /**
     * 添加商品到购物车
     * @return
     */
    @GetMapping("/addToCart")
    public String addToCart(@RequestParam("skuId") Long skuId,
                            @RequestParam("num")Integer num,
                            Model model) throws ExecutionException, InterruptedException {
        CartItem item =cartService.addToCart(skuId,num);
        return "success";
    }

}
