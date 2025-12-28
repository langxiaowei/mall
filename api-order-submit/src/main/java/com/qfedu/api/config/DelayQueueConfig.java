package com.qfedu.api.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class DelayQueueConfig {

    // ------------------- 名称定义 --------------------

    // 延时队列（订单等待关闭）
    public static final String ORDER_CLOSE_DELAY_QUEUE = "order.close.delay.queue";

    // 死信队列（真正执行关闭订单）
    public static final String ORDER_CLOSE_DEAD_QUEUE = "order.close.dead.queue";

    // 延时交换机
    public static final String ORDER_CLOSE_DELAY_EXCHANGE = "order.close.delay.exchange";

    // 死信交换机
    public static final String ORDER_CLOSE_DEAD_EXCHANGE = "order.close.dead.exchange";

    // 路由键
    public static final String ORDER_CLOSE_DELAY_ROUTING_KEY = "order.close.delay";
    public static final String ORDER_CLOSE_DEAD_ROUTING_KEY = "order.close.dead";


    // ------------------- Bean 定义 --------------------


    /**
     * 1️⃣ 延时队列
     * TTL 到期后会转发到死信交换机
     */
    @Bean
    public Queue orderCloseDelayQueue() {
        Map<String, Object> args = new HashMap<>();

        // TTL：30 分钟
        args.put("x-message-ttl", 60000);

        // 指定死信交换机
        args.put("x-dead-letter-exchange", ORDER_CLOSE_DEAD_EXCHANGE);

        // 指定死信 routing-key
        args.put("x-dead-letter-routing-key", ORDER_CLOSE_DEAD_ROUTING_KEY);

        return new Queue(ORDER_CLOSE_DELAY_QUEUE, true, false, false, args);
    }


    /**
     * 2️⃣ 死信队列
     */
    @Bean
    public Queue orderCloseDeadQueue() {
        return new Queue(ORDER_CLOSE_DEAD_QUEUE, true);
    }


    /**
     * 延时交换机
     */
    @Bean
    public DirectExchange orderCloseDelayExchange() {
        return new DirectExchange(ORDER_CLOSE_DELAY_EXCHANGE);
    }

    /**
     * 死信交换机
     */
    @Bean
    public DirectExchange orderCloseDeadExchange() {
        return new DirectExchange(ORDER_CLOSE_DEAD_EXCHANGE);
    }

    /**
     * 延时队列绑定延时交换机
     */
    @Bean
    public Binding delayBinding() {
        return BindingBuilder.bind(orderCloseDelayQueue())
                .to(orderCloseDelayExchange())
                .with(ORDER_CLOSE_DELAY_ROUTING_KEY);
    }

    /**
     * 死信队列绑定死信交换机
     */
    @Bean
    public Binding deadBinding() {
        return BindingBuilder.bind(orderCloseDeadQueue())
                .to(orderCloseDeadExchange())
                .with(ORDER_CLOSE_DEAD_ROUTING_KEY);
    }
}