package com.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

@Configuration
public class GuliMall_CorsConfiguration {

    @Bean
    public CorsWebFilter corsWebfilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration corsConfiguration = new CorsConfiguration();

        // 允许所有请求头
        corsConfiguration.addAllowedHeader("*");
        // 允许所有请求方法（GET、POST、PUT等）
        corsConfiguration.addAllowedMethod("*");
        // 允许前端开发地址（withCredentials=true 时不允许用 *）
        corsConfiguration.addAllowedOrigin("http://localhost:8001");
        // 允许携带cookie（前端axios设了withCredentials:true）
        corsConfiguration.setAllowCredentials(true);

        source.registerCorsConfiguration("/**", corsConfiguration);
        return new CorsWebFilter(source);
    }

}
