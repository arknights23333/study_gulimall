package com.product.controller;

import com.product.service.SkuInfoService;
import com.product.vo.SkuItemVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 商品详情页
 * 访问路径: /{skuId}.html → 由 product 服务直接渲染 Thymeleaf 模板
 */
@Controller
public class ItemController {

    @Autowired
    SkuInfoService skuInfoService;

    @GetMapping("/{skuId}.html")
    public String skuItem(@PathVariable("skuId") Long skuId, Model model) {

        SkuItemVo vo = skuInfoService.item(skuId);

        // 模板中通过 ${item.xxx} 访问 SkuItemVo 的字段
        model.addAttribute("item", vo);

        return "item";
    }

}
