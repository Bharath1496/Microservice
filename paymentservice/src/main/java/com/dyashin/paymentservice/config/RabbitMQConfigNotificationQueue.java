package com.dyashin.paymentservice.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

/**
 * Configures RabbitMQ for Notification Service.
 * Defines queue, exchange, and binding for notifications.
 */
@Service
public class RabbitMQConfigNotificationQueue {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQConfigNotificationQueue.class);

    @Value("${notification.queue}")
    private String notificationQueue;

    @Value("${notification.exchange}")
    private String notificationExchange;

    @Value("${notification.routingkey}")
    private String notificationRoutingKey;

    /** Initialize notification queue */
    @Bean
    public Queue notificationQueue() {
        log.info("Creating notification queue: {}", notificationQueue);
        return new Queue(notificationQueue);
    }

    /** Initialize notification exchange */
    @Bean
    public TopicExchange notificationExchange() {
        log.info("Creating notification exchange: {}", notificationExchange);
        return new TopicExchange(notificationExchange);
    }

    /** Bind notification queue to exchange with routing key */
    @Bean
    public Binding notificationBinding(Queue notificationQueue, TopicExchange notificationExchange) {
        return BindingBuilder.bind(notificationQueue)
                .to(notificationExchange)
                .with(notificationRoutingKey);
    }

}
