package com.dyashin.notificationservice.service;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.dyashin.notificationservice.dto.OrderRequestDTO;
import com.dyashin.notificationservice.dto.OrderResponseDTO;
import com.dyashin.notificationservice.entity.NotificationLogs;
import com.dyashin.notificationservice.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationService {

	private final NotificationRepository notificationReporitoty;
	private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

	/**
	 * Sends notification for a payment/order.
	 */
	public OrderResponseDTO sendNotification(OrderRequestDTO orderRequest, Long orderId) {
		log.info(" NotificationService :: sendNotification() ");
		log.info("[{}] Sending notification for orderId: {}, email: {}", orderId, orderRequest.getEmail());

		OrderResponseDTO response = null;
		if (orderId != 0) {
			Boolean isLogSuccess = logInDb(orderRequest, orderId);
			if (isLogSuccess) {
				response = OrderResponseDTO.builder().notificationStatus("completed")
						.message("Order confirmation sent to: " + orderRequest.getEmail() + " | orderId: " + orderId)
						.build(); 
				log.info("[{}] Notification completed for orderId: {}", orderId);
			}
			response = OrderResponseDTO.builder().notificationStatus("not completed")
					.message("Order cancellation sent to: " + orderRequest.getEmail() + " due to invalid orderId")
					.build();
			log.warn("[{}] Notification failed due to invalid orderId: {}", orderId);

		}
		return response;

	}

	private boolean logInDb(OrderRequestDTO orderRequestDto, Long orderId) {
		try {
			NotificationLogs log = NotificationLogs.builder().orderId(orderId)
					.message("payment is completed and order is confirmed").isTransactionCompleted(true)
					.email(orderRequestDto.getEmail()).messageType("success").time(LocalDateTime.now()).build();

			notificationReporitoty.save(log);
			return true;
		} catch (Exception e) {
			log.info("something went wrong while saving the or sending the message");
			return false;
		}

	}
}
