package com.order.config;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;

@Configuration
public class MyRabbitConfig {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 用 JSON 序列化消息体，替代默认的 JDK 序列化
     */
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * 定制 RabbitTemplate — 设置确认/回退回调
     * @PostConstruct: 构造器 + @Autowired 注入完成后执行，Bean 对外暴露前执行
     */
    @PostConstruct
    public void initRabbitTemplate() {
        // 1. 消息到达 Exchange 的回调（无论成功失败都回调）
        rabbitTemplate.setConfirmCallback(new RabbitTemplate.ConfirmCallback() {
            @Override
            public void confirm(CorrelationData correlationData, boolean ack, String cause) {
                if (ack) {
                    System.out.println("消息成功到达 Exchange: " + correlationData);
                } else {
                    System.out.println("消息未到达 Exchange: " + correlationData + "，原因: " + cause);
                }
            }
        });

        // 2. Exchange → Queue 路由失败的回调
        rabbitTemplate.setReturnCallback(new RabbitTemplate.ReturnCallback() {
            @Override
            public void returnedMessage(Message message, int replyCode, String replyText,
                                        String exchange, String routingKey) {
                System.out.println("消息路由失败! exchange=" + exchange
                        + ", routingKey=" + routingKey
                        + ", replyText=" + replyText
                        + ", message=" + new String(message.getBody()));
            }
        });
    }
}
