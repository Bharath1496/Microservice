package com.dyashin.notificationservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dyashin.notificationservice.dto.OrderRequestDTO;
import com.dyashin.notificationservice.dto.OrderResponseDTO;
import com.dyashin.notificationservice.service.NotificationService;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/notification")
@RequiredArgsConstructor
public class NotificationController {

	private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

	private final NotificationService notificationService;

	/**
	 * Endpoint to send notification for a payment/order.
	 */
	@PostMapping("/message")
	@CircuitBreaker(name = "notificationServiceCB",fallbackMethod = "getFallBackMethod")
	public OrderResponseDTO getNotificationMessage(@RequestBody com.dyashin.orderservice.dto.OrderRequestDTO orderRequet, Long orderId) {

		log.info(" NotificationController :: getNotificationMessage() ");
		log.info("[{}] Parameters - orderId: {}, productId: {}, email: {}", orderId, orderRequet.getProductId(),
				orderRequet.getEmail()); 

		// Call service layer to send notification
		 notificationService.sendNotification(orderRequet);
        OrderResponseDTO response = new OrderResponseDTO();
        BeanUtils.copyProperties(orderRequet, response);


		log.info("[{}] Notification sent | Status={}, Message={}", response.getNotificationStatus(),
				response.getMessage());

		return response;
	}
	
	public OrderResponseDTO getFallbackMethod(OrderRequestDTO orderRequest, Throwable e) {
	    // 1. Instantiate the DTO using the no-argument constructor.
	    OrderResponseDTO response = new OrderResponseDTO();

	    // 2. Use setters to populate the fields.
	    response.setOrderId(null);
	    response.setProductId(orderRequest.getProductId());
	    response.setProductName(orderRequest.getProductName());
	    response.setQuantity(orderRequest.getQuantity());
	    
	    // Set status fields
	    response.setOrderStatus("FAILED");
	    response.setInventoryStatus("Inventory service unavailable");
	    response.setPaymentStatus("PENDING");
	    response.setNotificationStatus("PENDING");
	    
	    // Set message
	    response.setMessage("Something went wrong , Please try again after some time .");

	    // 3. Return the constructed response.
	    return response;
	}

}
