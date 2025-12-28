package com.qfedu.stock.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String ORDER_EVENT_EXCHANGE = "order.event.exchange";
    public static final String ORDER_CLOSED_ROUTING_KEY = "order.closed";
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

    @Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}