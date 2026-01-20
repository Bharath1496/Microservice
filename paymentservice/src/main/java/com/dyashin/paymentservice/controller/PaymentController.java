package com.dyashin.paymentservice.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dyashin.paymentservice.dto.OrderRequestDTO;
import com.dyashin.paymentservice.dto.OrderResponseDTO;
import com.dyashin.paymentservice.service.PaymentService;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

	private final PaymentService paymentService;

	private static final Logger log = LogManager.getLogger(PaymentController.class);

	@PostMapping("/process")
	@CircuitBreaker(name="paymentServiceCB",fallbackMethod = "getFallbackMethod")
	public Mono<OrderResponseDTO> processPayment(@RequestBody com.dyashin.orderservice.dto.OrderRequestDTO orderRequest) {
		log.info(" PaymentController :: processPayment() ");

		// Process payment asynchronously
		 paymentService.processPaymentAndSendMail(orderRequest);
         return Mono.just(new OrderResponseDTO());

	}
	
	
	public Mono<OrderResponseDTO> getFallbackMethod(OrderRequestDTO orderRequest, Exception e) {
	    // 1. Instantiate the DTO using the no-argument constructor.
	    OrderResponseDTO response = new OrderResponseDTO();

	    // 2. Use setters to populate the fields.
	    response.setOrderId(null);
	    response.setProductId(orderRequest.getProductId());
	    response.setProductName(orderRequest.getProductName());
	    response.setQuantity(orderRequest.getQuantity());
	    response.setOrderStatus("FAILED");
	    response.setInventoryStatus("Inventory service unavailable");
	    response.setPaymentStatus("PENDING");
	    response.setNotificationStatus("PENDING");
	    response.setMessage("Something went wrong , Please try again after some time .");

	    // 3. Return the Mono containing the constructed response.
	    return Mono.just(response);
	}

}
