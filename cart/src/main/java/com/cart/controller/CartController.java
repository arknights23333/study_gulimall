package com.cart.controller;

import com.cart.interceptor.CartInterceptor;
import com.cart.service.CartService;
import com.cart.to.UserInfoTo;
import com.cart.vo.Cart;
import com.cart.vo.CartItem;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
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
    public String cartListPage(Model model) throws ExecutionException, InterruptedException {

        //1、快速得到用户信息,id,user-key
        UserInfoTo userInfoTo = CartInterceptor.threadLocal.get();
        System.out.println(userInfoTo);

        Cart cart = cartService.getCart();
        model.addAttribute("cart", cart);
        return "cartList";
    }

    /**
     * 添加商品到购物车
     * 完成后重定向到成功页，防止刷新页面重复提交
     */
    @GetMapping("/addToCart")
    public String addToCart(@RequestParam("skuId") Long skuId,
                            @RequestParam("num") Integer num) throws ExecutionException, InterruptedException {

        cartService.addToCart(skuId, num);
        return "redirect:/addToCartSuccess.html?skuId=" + skuId;
    }

    /**
     * 添加购物车成功页面
     * 重定向到该页面后，再次查询购物车数据，获取最新的 CartItem
     */
    @GetMapping("/addToCartSuccess.html")
    public String addToCartSuccessPage(@RequestParam("skuId") Long skuId, Model model) {
        CartItem item = cartService.getCartItem(skuId);
        model.addAttribute("item", item);
        return "success";
    }

    /**
     * 勾选/取消勾选购物车中的商品
     * @param skuId 商品ID
     * @param check 1=选中，0=取消
     */
    @GetMapping("/checkItem")
    public String checkItem(@RequestParam("skuId") Long skuId,
                            @RequestParam("check") Integer check) {
        cartService.checkItem(skuId, check);
        return "redirect:http://localhost:40000/cart.html";
    }

    /**
     * 修改购物车中商品的数量
     * @param skuId 商品ID
     * @param num   新数量
     */
    @GetMapping("/countItem")
    public String countItem(@RequestParam("skuId") Long skuId,
                            @RequestParam("num") Integer num) {
        cartService.changeItemCount(skuId, num);
        return "redirect:http://localhost:40000/cart.html";
    }

    /**
     * 删除购物车中的商品
     * @param skuId 要删除的商品ID
     */
    @GetMapping("/deleteItem")
    public String deleteItem(@RequestParam("skuId") Long skuId) {
        cartService.deleteItem(skuId);
        return "redirect:http://localhost:40000/cart.html";
    }

    /**
     * 获取当前用户购物车中选中的商品项（供订单服务远程调用）
     */
    @ResponseBody
    @GetMapping("/currentUserCartItems")
    public List<CartItem> getCurrentUserCartItems() {
        return cartService.getUserCartItems();
    }

}
