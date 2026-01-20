package com.dyashin.notificationservice.service;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.dyashin.baselayer.dto.OrderRequestDTO;
import com.dyashin.baselayer.entity.Transaction;
import com.dyashin.notificationservice.dto.OrderResponseDTO;
import com.dyashin.notificationservice.entity.NotificationLog;

import lombok.RequiredArgsConstructor;

/**
 * Service responsible for sending notifications (email/log) for orders/payments.
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final RabbitTemplate rabbitTemplate;
    private final JavaMailSender mailSender;

    @Value("${notification.exchange}")
    private String notificationExchange;

    @Value("${notification.routingkey}")
    private String notificationRoutingKey;

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    /**
     * Sends notification for a payment/order synchronously (called via controller/feign).
     */
    public OrderResponseDTO sendNotification(OrderRequestDTO orderRequest, Long orderId) {
        log.info("NotificationService :: sendNotification() | orderId={} email={}",
                orderId, orderRequest.getEmail());

        OrderResponseDTO response = new OrderResponseDTO();

        if (orderId != null && orderId != 0) {
            response.setNotificationStatus("completed");
            response.setMessage("Order confirmation sent to: " + orderRequest.getEmail() + " | orderId: " + orderId);
            log.info("Notification completed for orderId={}", orderId);
        } else {
            response.setNotificationStatus("not completed");
            response.setMessage("Order cancellation sent to: " + orderRequest.getEmail() + " due to invalid orderId");
            log.warn("Notification failed for orderId={}", orderId);
        }

        return response;
    }

    /**
     * Processes messages from the notification queue asynchronously.
     */
    @RabbitListener(queues = { "${notification.queue}" })
    public void sendNotificationForQueues(Transaction transaction) {
        if (transaction == null) {
            log.warn("Received null transaction from queue. Ignoring message.");
            return;
        }

        log.info("NotificationService :: sendNotificationForQueues() | orderId={} email={}",
                transaction.getOrderId(), transaction.getEmail());

        NotificationLog notification = new NotificationLog();
        notification.setOrdeId(transaction.getOrderId());
        notification.setFrom("ullasprabhakar22@gmail.com");
        notification.setTo(transaction.getEmail());
        notification.setProductId(transaction.getProductId());
        notification.setProductName(transaction.getProductName());
        notification.setPrice(transaction.getPrice());
        notification.setTime(LocalDateTime.now());

        if (transaction.getOrderId() != 0) {
            notification.setMessage("Order confirmed, and payment completed");
            notification.setMessageType("success");
            notification.setNotificationStatus("completed");
            notification.setPaymentStatus("completed");

            sendEmail(notification.getFrom(), notification.getTo(), "Order Confirmation",
                    buildEmailMessage(notification));

            log.info("Notification completed for orderId={}", transaction.getOrderId());
        } else {
            notification.setMessage("Order not confirmed, payment not completed");
            notification.setMessageType("failure");
            notification.setNotificationStatus("not completed");
            notification.setPaymentStatus("not completed");

            log.warn("Notification failed for orderId={} or unsuccessful transaction",
                    transaction.getOrderId());
        }
    }

    /**
     * Helper method to send email.
     */
    public void sendEmail(String from, String to, String subject, String message) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(from);
        mail.setTo(to);
        mail.setSubject(subject);
        mail.setText(message);

        mailSender.send(mail);
        log.info("Email sent successfully to: {}", to);
    }

    /**
     * Builds formatted email message from NotificationLog.
     */
    private String buildEmailMessage(NotificationLog notification) {
        return String.format(
                "Message: %s%nType: %s%nPayment Status: %s%nProduct: %s%nPrice: %.2f%nTime: %s",
                notification.getMessage(),
                notification.getMessageType(),
                notification.getPaymentStatus(),
                notification.getProductName(),
                notification.getPrice(),
                notification.getTime()
        );
    }
}
