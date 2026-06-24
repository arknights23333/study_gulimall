package com.product.controller;

import com.product.service.CategoryService;
import com.product.vo.Catelog2Vo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

@Controller
public class IndexController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 首页一级分类数据，以 JSON 返回
     */
    @ResponseBody
    @GetMapping({"/", "/index.html"})
    public String indexPage(Model model) {
        Map<String, List<Catelog2Vo>> catalogJson = categoryService.getCatalogJson();
        model.addAttribute("catalogs", catalogJson);
        return "index";
    }

    /**
     * 首页三级分类 JSON 接口
     */
    @ResponseBody
    @GetMapping("/index/catalog.json")
    public Map<String, List<Catelog2Vo>> getCatalogJson() {
        Map<String, List<Catelog2Vo>> catalogJson = categoryService.getCatalogJson();
        return catalogJson;
    }
}
