package com.common.config;

import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.session.data.redis.config.annotation.web.http.EnableRedisHttpSession;
import org.springframework.session.web.http.CookieSerializer;
import org.springframework.session.web.http.DefaultCookieSerializer;

/**
 * Spring Session + Redis 分布式会话配置
 * <p>
 * 启用方式：需要 Session 共享的模块，在 application.yml 中加：
 * <pre>
 * gulimall.session.enabled=true
 * </pre>
 * 前提：该模块没有禁用 RedisAutoConfiguration，并配置了 spring.redis.*。
 *
 * @author gulimall
 */
@Configuration
@EnableRedisHttpSession
@ConditionalOnProperty(prefix = "gulimall.session", name = "enabled", havingValue = "true", matchIfMissing = false)
@AutoConfigureAfter(RedisAutoConfiguration.class)
public class GulimallSessionConfig {

    /**
     * 用 Jackson JSON 替代 Java 原生序列化
     * 好处：存入 Redis 是可读 JSON，不用 implement Serializable，跨模块无 ClassNotFoundException
     */
    @Bean
    public RedisSerializer<Object> springSessionDefaultRedisSerializer() {
        return new GenericJackson2JsonRedisSerializer();
    }

    /**
     * Cookie 自定义：
     *   Domain=.gulimall.com  → auth/cart/order 等所有子域名共享同一 Cookie
     *   CookieName=GULISESSION → 替换默认 JSESSIONID，避免和 Tomcat 自带的冲突
     */
    @Bean
    public CookieSerializer cookieSerializer() {
        DefaultCookieSerializer serializer = new DefaultCookieSerializer();
        serializer.setDomainName("gulimall.com");       // 带点或不带点效果一样，DefaultCookieSerializer 会自动补
        serializer.setCookieName("GULISESSION");
        return serializer;
    }
}
