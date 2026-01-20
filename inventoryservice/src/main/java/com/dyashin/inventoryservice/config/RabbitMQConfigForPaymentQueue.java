package com.dyashin.inventoryservice.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

/**
 * RabbitMQ configuration for handling payment-related messaging.
 */
@Configuration
public class RabbitMQConfigForPaymentQueue {

    private static final Logger LOGGER = LoggerFactory.getLogger(RabbitMQConfigForPaymentQueue.class);

    @Value("${payment.queue}")
    private String paymentQueue;

    @Value("${payment.exchange}")
    private String paymentExchange;

    @Value("${payment.routingkey}")
    private String paymentRoutingKey;

    /**
     * Defines the payment queue.
     */
    @Bean
    public Queue paymentQueue() {
        LOGGER.info("Initializing payment queue: {} with exchange: {}", paymentQueue, paymentExchange);
        return new Queue(paymentQueue, true);
    }

    /**
     * Defines the topic exchange for payments.
     */
    @Bean
    public TopicExchange paymentExchange() {
        return new TopicExchange(paymentExchange);
    }

    /**
     * Binds the payment queue to its exchange using the routing key.
     */
    @Bean
    public Binding paymentBinding(Queue paymentQueue, TopicExchange paymentExchange) {
        return BindingBuilder.bind(paymentQueue).to(paymentExchange).with(paymentRoutingKey);
    }

    /**
     * Converts messages to JSON format for consistent serialization.
     */
    @Bean
    public MessageConverter paymentMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /**
     * Configures RabbitTemplate with a JSON message converter.
     */
    @Bean
    public AmqpTemplate paymentAmqpTemplate(ConnectionFactory connectionFactory, MessageConverter paymentMessageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(paymentMessageConverter);
        return rabbitTemplate;
    }
}
