package com.search.controller;

import com.search.service.MallSearchService;
import com.search.vo.SearchParam;
import com.search.vo.SearchResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/search")
public class SearchController {

    @Autowired
    private MallSearchService mallSearchService;

    /**
     * 商品检索页面
     * 前端传来的所有查询参数自动绑定到 SearchParam
     */
    @GetMapping("/list.html")
    public String listPage(SearchParam param, Model model, HttpServletRequest request) {
        // queryString 可能为 null（首次访问无参数时），设为空串避免模板中 null 拼接
        // 必须去掉 pageNum，否则翻页后 queryString 里会有两个 pageNum，SpringMVC 取第一个导致卡死
        String queryString = request.getQueryString();
        if (queryString != null) {
            queryString = queryString.replaceAll("&?pageNum=\\d+", "");
            // replaceAll 后开头可能残留 &，清理掉
            if (queryString.startsWith("&")) {
                queryString = queryString.substring(1);
            }
        }
        param.set_queryString(queryString != null ? queryString : "");
        SearchResult result = mallSearchService.search(param);
        model.addAttribute("result", result);
        // 将 searchParam 放入 model，供模板使用（Thymeleaf 3.0+ 禁止在属性处理器中直接访问 ${param.xxx}）
        model.addAttribute("searchParam", param);
        return "list";
    }
}