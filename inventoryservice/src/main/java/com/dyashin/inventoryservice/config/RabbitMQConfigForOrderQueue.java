package com.dyashin.inventoryservice.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ configuration for handling order-related messages.
 */
@Configuration
public class RabbitMQConfigForOrderQueue {

    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMQConfigForOrderQueue.class);

    @Value("${order.queue}")
    private String orderQueue;

    @Value("${order.exchange}")
    private String orderExchange;

    @Value("${order.routingkey}")
    private String orderRoutingKey;

    @Value("${my.env}")
    private String environment;

    /**
     * Defines the order queue.
     */
    @Bean
    public Queue orderQueue() {
        LOGGER.info("The environment is: {}", environment);
        LOGGER.info("Initializing queue: {} with exchange: {}", orderQueue, orderExchange);
        return new Queue(orderQueue, true);
    }

    /**
     * Defines the topic exchange for orders.
     */
    @Bean
    public TopicExchange orderExchange() {
        return new TopicExchange(orderExchange);
    }

    /**
     * Binds the queue to the exchange using the routing key.
     */
    @Bean
    public Binding orderBinding(Queue orderQueue, TopicExchange orderExchange) {
        return BindingBuilder.bind(orderQueue).to(orderExchange).with(orderRoutingKey);
    }
}
