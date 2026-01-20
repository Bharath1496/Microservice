package com.dyashin.paymentservice.config;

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
 * Configures RabbitMQ for Payment Service.
 * Sets up queue, exchange, binding, and message converter.
 */
@Configuration
public class RabbitMQConfigForPaymentQueue {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQConfigForPaymentQueue.class);

    @Value("${payment.queue}")
    private String paymentQueue;

    @Value("${payment.exchange}")
    private String paymentExchange;

    @Value("${payment.routingkey}")
    private String paymentRoutingKey;

    @Bean
    public Queue paymentQueue() {
        log.info("Initializing RabbitMQ queue: {}", paymentQueue);
        return new Queue(paymentQueue);
    }

    @Bean
    public TopicExchange paymentExchange() {
        log.info("Initializing RabbitMQ exchange: {}", paymentExchange);
        return new TopicExchange(paymentExchange);
    }

    @Bean
    public Binding paymentBinding() {
        log.info("Binding queue '{}' to exchange '{}' with routing key '{}'",
                paymentQueue, paymentExchange, paymentRoutingKey);
        return BindingBuilder.bind(paymentQueue())
                .to(paymentExchange())
                .with(paymentRoutingKey);
    }

    @Bean
    public MessageConverter paymentConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public AmqpTemplate paymentTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(paymentConverter());
        log.info("RabbitTemplate configured with Jackson2JsonMessageConverter");
        return rabbitTemplate;
    }
}
