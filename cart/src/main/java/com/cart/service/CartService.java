package com.cart.service;

import com.cart.vo.Cart;
import com.cart.vo.CartItem;

import java.util.List;
import java.util.concurrent.ExecutionException;

public interface CartService {
    CartItem addToCart(Long skuId, Integer num) throws ExecutionException, InterruptedException;

    /**
     * 获取购物车中指定商品
     */
    CartItem getCartItem(Long skuId);

    /**
     * 获取当前用户的整个购物车
     */
    Cart getCart() throws ExecutionException, InterruptedException;

    /**
     * 勾选/取消勾选购物车中指定商品
     * @param skuId 商品ID
     * @param check 1=选中，0=取消
     */
    void checkItem(Long skuId, Integer check);

    /**
     * 修改购物车中商品的数量
     * @param skuId 商品ID
     * @param num   新数量
     */
    void changeItemCount(Long skuId, Integer num);

    /**
     * 删除购物车中的商品
     * @param skuId 要删除的商品ID
     */
    void deleteItem(Long skuId);

    /**
     * 获取当前用户购物车中选中的商品项
     */
    List<CartItem> getUserCartItems();
}
