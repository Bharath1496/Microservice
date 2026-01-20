package com.dyashin.paymentservice.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dyashin.baselayer.dto.OrderRequestDTO;
import com.dyashin.paymentservice.dto.OrderResponseDTO;
import com.dyashin.paymentservice.service.PaymentService;

import lombok.RequiredArgsConstructor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private static final Logger log = LogManager.getLogger(PaymentController.class);

    /** Process payment asynchronously with circuit breaker */
    @PostMapping("/process")
    @CircuitBreaker(name = "paymentServiceCB", fallbackMethod = "getFallbackMethod")
    public Mono<OrderResponseDTO> processPayment(@RequestBody OrderRequestDTO orderRequest) {
        log.info("Processing payment for productId: {}", orderRequest.getProductId());
        return paymentService.processPaymentAndSendMail(orderRequest);
    }

    /** Fallback method for circuit breaker */
    public Mono<OrderResponseDTO> getFallbackMethod(OrderRequestDTO orderRequest, Exception e) {
        log.error("Fallback triggered for payment service: {}", e.getMessage());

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

        return Mono.just(response);
    }
}
