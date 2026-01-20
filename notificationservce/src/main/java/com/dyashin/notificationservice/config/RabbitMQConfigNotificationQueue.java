package com.dyashin.notificationservice.config;

import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.logging.Logger;

/**
 * RabbitMQ configuration for Notification Service.
 * Defines queue, exchange, binding, and message converter.
 */
@Configuration
public class RabbitMQConfigNotificationQueue {


    @Value("${notification.queue}")
    private String notificationQueue;

    @Value("${notification.exchange}")
    private String notificationExchange;

    @Value("${notification.routingkey}")
    private String notificationRoutingKey;

    @Value("${my.env}")
    private String environment;

    private final Logger log = Logger.getLogger(RabbitMQConfigNotificationQueue.class.getName());


    /** Notification queue bean */
    @Bean
    public Queue notificationQueue() {
        log.info("my environment is:"+ environment);
        return new Queue(notificationQueue);
    }

    /** Notification topic exchange bean */
    @Bean
    public TopicExchange notificationExchange() {
        return new TopicExchange(notificationExchange);
    }

    /** Bind queue to exchange with routing key */
    @Bean
    public Binding notificationBinding() {
        return BindingBuilder.bind(notificationQueue())
                .to(notificationExchange())
                .with(notificationRoutingKey);
    }

    /** Message converter using Jackson JSON */
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /** RabbitTemplate bean with JSON message converter */
    @Bean
    public AmqpTemplate notificationRabbitTemplete(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;
    }
}
