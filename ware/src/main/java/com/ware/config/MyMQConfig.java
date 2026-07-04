package com.ware.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Exchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class MyMQConfig {

    /**
     * 库存延迟队列
     * 消息过期后自动转入死信队列 stock.release.stock.queue
     */
    @Bean
    public Queue stockDelayQueue() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", "stock-event-exchange");
        args.put("x-dead-letter-routing-key", "stock.release");
        args.put("x-message-ttl", 120000); // 2 分钟
        return new Queue("stock.delay.queue",
                true,
                false,
                false,
                args);
    }

    /**
     * 库存释放队列（死信队列），消费过期未解锁的库存
     */
    @Bean
    public Queue stockReleaseStockQueue() {
        return new Queue("stock.release.stock.queue",
                true,
                false,
                false);
    }

    /**
     * 库存事件交换机
     */
    @Bean
    public Exchange stockEventExchange() {
        return new TopicExchange("stock-event-exchange",
                true,
                false);
    }

    /**
     * 延迟队列绑定：下单锁库存时发消息到这里
     */
    @Bean
    public Binding stockDelayBinding() {
        return new Binding("stock.delay.queue", Binding.DestinationType.QUEUE,
                "stock-event-exchange",
                "stock.locked",
                null);
    }

    /**
     * 释放队列绑定：过期消息路由到释放队列
     */
    @Bean
    public Binding stockReleaseBinding() {
        return new Binding("stock.release.stock.queue", Binding.DestinationType.QUEUE,
                "stock-event-exchange",
                "stock.release",
                null);
    }
}
