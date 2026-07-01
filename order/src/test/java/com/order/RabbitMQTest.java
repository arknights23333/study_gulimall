package com.order;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RunWith(SpringRunner.class)
@SpringBootTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class RabbitMQTest {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQTest.class);

    @Autowired
    private AmqpAdmin amqpAdmin;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 1. 创建 Exchange
     */
    @Test
    public void test01_createExchange() {
        DirectExchange directExchange = new DirectExchange("hello-java-exchange", true, false, null);
        amqpAdmin.declareExchange(directExchange);
        log.info("Exchange[{}] 创建成功", "hello-java-exchange");
    }

    /**
     * 2. 创建 Queue
     */
    @Test
    public void test02_createQueue() {
        Queue queue = new Queue("hello-java-queue", true, false, false, null);
        amqpAdmin.declareQueue(queue);
        log.info("Queue[{}] 创建成功", "hello-java-queue");
    }

    /**
     * 3. 创建 Binding
     */
    @Test
    public void test03_createBinding() {
        Binding binding = new Binding("hello-java-queue", Binding.DestinationType.QUEUE,
                "hello-java-exchange", "hello.java", null);
        amqpAdmin.declareBinding(binding);
        log.info("Binding[{} -> {}] 创建成功", "hello-java-exchange", "hello-java-queue");
    }

    /**
     * 4. 发送消息
     */
    @Test
    public void test04_sendMessage() {
        rabbitTemplate.convertAndSend("hello-java-exchange", "hello.java", "Hello, RabbitMQ!");
        log.info("消息发送成功");
    }

    /**
     * 5. 发送消息 — 科比
     */
    @Test
    public void test05_sendKobeMessage() {
        rabbitTemplate.convertAndSend("hello-java-exchange", "hello.java", "科比");
        log.info("科比消息发送成功");
    }
}
