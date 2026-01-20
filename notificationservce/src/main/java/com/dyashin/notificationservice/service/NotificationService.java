package com.dyashin.notificationservice.service;

import java.time.LocalDateTime;

import com.dyashin.orderservice.dto.OrderRequestDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.dyashin.notificationservice.dto.OrderResponseDTO;
import com.dyashin.notificationservice.entity.NotificationLogs;
import com.dyashin.notificationservice.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationService {

	private final NotificationRepository notificationReporitoty;
    private final JavaMailSender mailSender;
	private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

	/**
	 * Sends notification for a payment/order.
	 */
    @KafkaListener(topics = "notification", groupId = "group-c")
	public void sendNotification(com.dyashin.orderservice.dto.OrderRequestDTO orderRequest) {
		log.info(" NotificationService :: sendNotification() ");
        log.info(orderRequest.getProductName());
        log.info(String.valueOf(orderRequest.getProductId()));
		log.info("[{}] Sending notification for orderId: {}, email: {}", orderRequest.getEmail());

		OrderResponseDTO response = null;
		if (orderRequest.getProductId() != 0) {
			Boolean isLogSuccess = logInDb(orderRequest);
			if (isLogSuccess) {
				response = OrderResponseDTO.builder()
                        .notificationStatus("completed")
                        .message("Order confirmation sent to: " + orderRequest.getEmail() + " | orderId: " + orderRequest.getProductId())
                        .productId(orderRequest.getProductId())
                        .quantity(orderRequest.getQuantity())
                        .price(orderRequest.getPrice())
                        .discountPrice(orderRequest.getPrice())
                        .build();
                log.info("[{}] Notification completed for orderId: {}", orderRequest.getProductId());
			}
			response = OrderResponseDTO.builder().notificationStatus("not completed")
                    .message("Order cancellation sent to: " + orderRequest.getEmail() + " due to invalid orderId")
                    .productId(orderRequest.getProductId())
                    .quantity(orderRequest.getQuantity())
                    .price(orderRequest.getPrice())
                    .discountPrice(orderRequest.getPrice())
                    .build();
			log.warn("[{}] Notification failed due to invalid orderId: {}", orderRequest.getProductId());

		}
        String emailBody =
                "Order Status Update\n" +
                        "---------------------------\n" +
                        "Product ID     : " + response.getProductId() + "\n" +
                        "Quantity       : " + response.getQuantity() + "\n" +
                        "Price          : " + response.getPrice() + "\n" +
                        "Final Price    : " + response.getDiscountPrice() + "\n" +
                        "Status         : " + response.getNotificationStatus() + "\n\n" +
                        "Message:\n" + response.getMessage() + "\n";

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(orderRequest.getEmail());
        message.setSubject("Order Update for Product ID: " + orderRequest.getProductId());
        message.setText(emailBody);
        message.setFrom("ullasprabhakar22@gmail.com");

        mailSender.send(message);

        System.out.println("Email sent successfully!");
	}

	private boolean logInDb(OrderRequestDTO orderRequestDto) {
		try {
			NotificationLogs log = NotificationLogs.builder().orderId((long)orderRequestDto.getProductId())
					.message("payment is completed and order is confirmed").isTransactionCompleted(true)
					.email(orderRequestDto.getEmail()).messageType("success").time(LocalDateTime.now()).build();

			notificationReporitoty.save(log);
			return true;
		} catch (Exception e) {
			log.info("something went wrong while saving the or sending the message");
			return true;
		}

	}
}
