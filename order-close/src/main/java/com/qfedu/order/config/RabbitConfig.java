package com.qfedu.order.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    // 关单事件交换机
    public static final String ORDER_EVENT_EXCHANGE = "order.event.exchange";
    // 订单关闭 routing key
    public static final String ORDER_CLOSED_ROUTING_KEY = "order.closed";
    // 队列名称（库存服务那边也要用这个名字绑定）
    public static final String ORDER_CLOSED_QUEUE = "order.closed.queue";

    @Bean
    public Exchange orderEventExchange() {
        return ExchangeBuilder
                .topicExchange(ORDER_EVENT_EXCHANGE)
                .durable(true)
                .build();
    }

    @Bean
    public Queue orderClosedQueue() {
        return QueueBuilder
                .durable(ORDER_CLOSED_QUEUE)
                .build();
    }

    @Bean
    public Binding orderClosedBinding() {
        return BindingBuilder
                .bind(orderClosedQueue())
                .to(orderEventExchange())
                .with(ORDER_CLOSED_ROUTING_KEY)
                .noargs();
    }

    // 使用 JSON 序列化消息
    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}