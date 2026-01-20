package com.dyashin.notificationservice.controller;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import com.dyashin.baselayer.dto.OrderRequestDTO;
import com.dyashin.notificationservice.dto.OrderResponseDTO;
import com.dyashin.notificationservice.service.NotificationService;

import lombok.RequiredArgsConstructor;

/**
 * Controller for handling notification requests.
 */
@RestController
@RequestMapping("/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    /**
     * Send notification for a payment/order.
     */
    @PostMapping("/message")
    @CircuitBreaker(name = "notificationServiceCB", fallbackMethod = "getFallbackMethod")
    public OrderResponseDTO getNotificationMessage(@RequestBody OrderRequestDTO orderRequest, Long orderId) {
        log.info("NotificationController :: getNotificationMessage() | orderId={} productId={} email={}",
                orderId, orderRequest.getProductId(), orderRequest.getEmail());

        OrderResponseDTO response = notificationService.sendNotification(orderRequest, orderId);

        log.info("Notification sent | Status={}, Message={}", response.getNotificationStatus(),
                response.getMessage());
        return response;
    }

    /**
     * Fallback method if notification service is unavailable.
     */
    public OrderResponseDTO getFallbackMethod(OrderRequestDTO orderRequest, Throwable e) {
        log.error("Fallback triggered for notification service: {}", e.getMessage());

        OrderResponseDTO response = new OrderResponseDTO();
        response.setOrderId(null);
        response.setProductId(orderRequest.getProductId());
        response.setProductName(orderRequest.getProductName());
        response.setQuantity(orderRequest.getQuantity());
        response.setOrderStatus("FAILED");
        response.setInventoryStatus("Inventory service unavailable");
        response.setPaymentStatus("PENDING");
        response.setNotificationStatus("PENDING");
        response.setMessage("Something went wrong. Please try again later.");
        return response;
    }
}
