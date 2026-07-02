package com.cart.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.cart.feign.ProductFeignService;
import com.cart.interceptor.CartInterceptor;
import com.cart.service.CartService;
import com.cart.to.UserInfoTo;
import com.cart.vo.Cart;
import com.cart.vo.CartItem;
import com.cart.vo.SkuInfoVo;
import com.common.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.BoundHashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    StringRedisTemplate redisTemplate;

    @Autowired
    ProductFeignService productFeignService;

    @Autowired
    ThreadPoolExecutor executor;



    private final String CART_PREFIX = "gulimall:cart:";

    // ======================== 对外 Service 方法 ========================

    /**
     * 添加商品到购物车
     * 1. 已有该 skuId → 累加数量，更新 Redis
     * 2. 没有该 skuId → 远程查商品信息 + 销售属性，写入 Redis
     * 操作 Key 由 getCartOpertions() 根据登录状态自动选择（userId 或 userKey）
     */
    @Override
    public CartItem addToCart(Long skuId, Integer num) throws ExecutionException, InterruptedException {
        BoundHashOperations<String, Object, Object> cartOps = getCartOpertions();
        // 1、判断购物车是否已有该商品
        Object existing = cartOps.get(skuId.toString());
        if (existing != null) {
            // 已有：叠加数量，更新总价
            CartItem cartItem = JSON.parseObject((String) existing, CartItem.class);
            cartItem.setCount(cartItem.getCount() + num);
            String s = JSON.toJSONString(cartItem);
            cartOps.put(skuId.toString(), s);
            return cartItem;
        }
        // 2、没有则该商品首次加入购物车
        CartItem cartItem = new CartItem();
        CompletableFuture<Void> getSkuInfoTask = CompletableFuture.runAsync(() -> {
            // 远程查询当前要添加的商品的信息
            R skuInfo = productFeignService.getSkuInfo(skuId);
            SkuInfoVo data = skuInfo.getData("skuInfo", new TypeReference<SkuInfoVo>() {
            });

            cartItem.setCheck(true);
            cartItem.setCount(num);
            cartItem.setImage(data.getSkuDefaultImg());
            cartItem.setTitle(data.getSkuTitle());
            cartItem.setSkuId(skuId);
            cartItem.setPrice(data.getPrice());
            cartItem.setWeight(data.getWeight());
        }, executor);
        // 远程查询sku的组合信息
        CompletableFuture<Void> getAttrSaleValues = CompletableFuture.runAsync(() -> {
            List<String> values = productFeignService.getSkuSaleAttrValues(skuId);
            cartItem.setSkuAttr(values);
        }, executor);
        CompletableFuture.allOf(getAttrSaleValues,getSkuInfoTask).get();
        String s = JSON.toJSONString(cartItem);
        cartOps.put(skuId.toString(), s);
        return cartItem;
    }

    /**
     * 从购物车 Redis Hash 中取单个商品（按 skuId）
     * 用于 addToCartSuccess 页面展示刚加入的商品
     */
    @Override
    public CartItem getCartItem(Long skuId) {
        BoundHashOperations<String, Object, Object> cartOps = getCartOpertions();
        Object o = cartOps.get(skuId.toString());
        if (o == null) {
            return null;
        }
        return JSON.parseObject((String) o, CartItem.class);
    }

    /**
     * 获取当前用户的整个购物车
     * - 已登录：先合并临时购物车（userKey）到登录购物车（userId），合并后清空临时购物车
     * - 未登录：直接取临时购物车（userKey）
     */
    @Override
    public Cart getCart() throws ExecutionException, InterruptedException {
        Cart cart = new Cart();
        UserInfoTo userInfoTo = CartInterceptor.threadLocal.get();
        if (userInfoTo.getUserId() != null) {
            //1、登录
            String cartKey = CART_PREFIX + userInfoTo.getUserId();
            //2、如果临时购物车的数据还没有进行合并【合并购物车】
            String tempCartKey = CART_PREFIX + userInfoTo.getUserKey();
            List<CartItem> tempCartItems = getCartItems(tempCartKey);
            if (tempCartItems != null) {
                //临时购物车有数据，需要合并
                for (CartItem item : tempCartItems) {
                    addToCart(item.getSkuId(), item.getCount());
                }
                //合并完成后清除临时购物车
                clearCart(tempCartKey);
            }
            //3、获取登录后的购物车的数据【包含合并过来的临时购物车的数据，和登录后的购物车的数据】
            List<CartItem> cartItems = getCartItems(cartKey);
            cart.setItems(cartItems);
        } else {
            //2、没登录
            String cartKey = CART_PREFIX + userInfoTo.getUserKey();
            List<CartItem> cartItems = getCartItems(cartKey);
            cart.setItems(cartItems);
        }
        return cart;
    }

    /**
     * 勾选/取消勾选购物车中指定商品
     * 从 Redis 取出该 skuId 的 CartItem → 修改 check 字段 → 写回 Redis
     */
    @Override
    public void checkItem(Long skuId, Integer check) {
        BoundHashOperations<String, Object, Object> cartOps = getCartOpertions();
        Object o = cartOps.get(skuId.toString());
        if (o != null) {
            CartItem cartItem = JSON.parseObject((String) o, CartItem.class);
            cartItem.setCheck(check == 1);
            String s = JSON.toJSONString(cartItem);
            cartOps.put(skuId.toString(), s);
        }
    }

    /**
     * 修改购物车中商品的数量
     * 从 Redis 取出该 skuId 的 CartItem → 修改 count → 写回 Redis
     */
    @Override
    public void changeItemCount(Long skuId, Integer num) {
        BoundHashOperations<String, Object, Object> cartOps = getCartOpertions();
        Object o = cartOps.get(skuId.toString());
        if (o != null) {
            CartItem cartItem = JSON.parseObject((String) o, CartItem.class);
            cartItem.setCount(num);
            String s = JSON.toJSONString(cartItem);
            cartOps.put(skuId.toString(), s);
        }
    }

    /**
     * 删除购物车中指定商品
     * 从 Redis Hash 中删除该 skuId 对应的 field
     */
    @Override
    public void deleteItem(Long skuId) {
        BoundHashOperations<String, Object, Object> cartOps = getCartOpertions();
        cartOps.delete(skuId.toString());
    }

    // ======================== 内部工具方法 ========================

    /**
     * 根据 cartKey 取 Redis Hash 的全部 values，反序列化为 List&lt;CartItem&gt;
     * 不区分登录/未登录，只认传入的 Key
     */
    private List<CartItem> getCartItems(String cartKey) {
        BoundHashOperations<String, Object, Object> hashOps = redisTemplate.boundHashOps(cartKey);
        List<Object> values = hashOps.values();
        if (values != null && values.size() > 0) {
            List<CartItem> collect = values.stream().map((obj) -> {
                String str = (String) obj;
                CartItem cartItem = JSON.parseObject(str, CartItem.class);
                return cartItem;
            }).collect(Collectors.toList());
            return collect;
        }
        return null;
    }

    /**
     * 获取当前用户购物车中选中的商品项（供订单服务远程调用）
     * 只返回已登录用户、已勾选的商品，并更新为最新价格
     */
    @Override
    public List<CartItem> getUserCartItems() {
        UserInfoTo userInfoTo = CartInterceptor.threadLocal.get();
        if (userInfoTo.getUserId() == null) {
            return null;
        }
        String cartKey = CART_PREFIX + userInfoTo.getUserId();
        List<CartItem> cartItems = getCartItems(cartKey);
        if (cartItems == null) {
            return null;
        }
        // 获取所有被选中的购物项，并更新为最新价格
        List<CartItem> collect = cartItems.stream()
                .filter(CartItem::getCheck)
                .map(item -> {
                    R r = productFeignService.getPrice(item.getSkuId());
                    String data = (String) r.get("data");
                    item.setPrice(new BigDecimal(data));
                    return item;
                })
                .collect(Collectors.toList());
        return collect;
    }

    /**
     * 根据 cartKey 删除整个 Redis Hash Key
     * 用于合并完成后清除临时购物车，防止下次重复合并
     */
    private void clearCart(String cartKey) {
        redisTemplate.delete(cartKey);
    }

    /**
     * 从 ThreadLocal 取当前用户身份，拼出 cartKey 并返回 BoundHashOperations
     * - 已登录 → gulimall:cart:{userId}
     * - 未登录 → gulimall:cart:{userKey}
     */
    private BoundHashOperations<String, Object, Object> getCartOpertions() {
        UserInfoTo userInfoTo = CartInterceptor.threadLocal.get();
        String cartKey = "";
        if (userInfoTo.getUserId() != null) {
            //gulimall:cart:1
            cartKey = CART_PREFIX + userInfoTo.getUserId();
        } else {
            cartKey = CART_PREFIX + userInfoTo.getUserKey();
        }
        BoundHashOperations<String, Object, Object> opertions = redisTemplate.boundHashOps(cartKey);
        return opertions;
    }
}
