package com.order.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

/**
 * Feign 远程调用配置 —— 解决请求头丢失问题
 * <p>
 * Feign 发起远程调用时，本质是新建一个 HTTP 请求，
 * 默认不会携带原请求的 Cookie 等请求头数据。
 * 通过 RequestInterceptor 手动把原请求的 Cookie 同步到新请求中。
 */
@Configuration
public class GuliFeignConfig {

    @Bean("requestInterceptor")
    public RequestInterceptor requestInterceptor() {
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate template) {
                // 1、拿到当前请求（浏览器→网关→本服务的那个请求）
                ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attributes != null) {
                    HttpServletRequest request = attributes.getRequest();
                    // 2、同步 Cookie（Session 信息靠 Cookie 传递）
                    String cookie = request.getHeader("Cookie");
                    if (cookie != null) {
                        template.header("Cookie", cookie);
                    }
                }
            }
        };
    }
}
