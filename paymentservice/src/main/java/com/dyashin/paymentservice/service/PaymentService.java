package com.dyashin.paymentservice.service;

import java.time.LocalDateTime;
import java.util.UUID;

import com.dyashin.orderservice.dto.OrderRequestDTO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.dyashin.paymentservice.dto.OrderResponseDTO;
import com.dyashin.paymentservice.entity.Transaction;
import com.dyashin.paymentservice.exception.PaymentProcessingException;
import com.dyashin.paymentservice.feing.FeignService;
import com.dyashin.paymentservice.repository.PaymentRepository;
import com.dyashin.paymentservice.util.CouponValidation;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import reactor.core.publisher.Mono;

@Service
@Log4j2
@RequiredArgsConstructor
public class PaymentService {

	private final PaymentRepository repository;
	private final WebClient.Builder webClient;
	private final FeignService feignService;
    private final KafkaTemplate<String, com.dyashin.orderservice.dto.OrderRequestDTO> kafkaTemplate;

	public Mono<OrderResponseDTO> processPayment(com.dyashin.orderservice.dto.OrderRequestDTO orderRequest) {
		log.info("PaymentService :: processPayment()");

		String traceId = UUID.randomUUID().toString();
        System.out.println(orderRequest.getEmail());
        kafkaTemplate.send("notification",0,null,orderRequest)
                .thenAccept(response -> {
                    log.info("payment success passed to notification service");
                });

            getInventoryByIdAsync(orderRequest);
		return getInventoryByIdAsync(orderRequest).map(respose -> {
			log.info("TraceId - {}", traceId);
			log.info("Parameters - email: {}, productId: {}, couponCode: {}", orderRequest.getEmail(),
					orderRequest.getProductId(), orderRequest.getCouponCode());

			// Business validation
			double discountPrice = CouponValidation.costReductionOnCoupon(orderRequest.getCouponCode(),
					orderRequest.getPrice(), orderRequest.getQuantity());

			log.info("TraceId - {} | Discount calculated | Discounted Price={}", traceId, discountPrice);

			for (int i = 1; i <= 10; i++) {
				log.info("TraceId - {} | Payment processing step {}/10", traceId, i);
				try {
					Thread.sleep(1000);
					System.out.println("processing.....");
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new PaymentProcessingException("Payment interrupted", e);
				}
			}
			try {
				Long orderId = (long) CouponValidation.getOrderId();

				Transaction details = Transaction.builder().orderId(orderId).productId(respose.getProductId())
						.productName(respose.getProductName()).email(orderRequest.getEmail())
						.quantity(respose.getQuantity()).price(respose.getPrice()).discountPrice(discountPrice)
						.time(LocalDateTime.now()).build();

				repository.save(details);
				log.info("TraceId - {} | Transaction saved | OrderId={}", traceId, orderId);

                return OrderResponseDTO.builder().orderId(orderId).paymentStatus("Payment completed")
                        .price(respose.getPrice()).discountPrice(discountPrice).productId(1).quantity(1).build();

			} catch (Exception e) {
				throw new PaymentProcessingException("Failed to save transaction", e);
			}

		}

		);

	}

    @KafkaListener(topics = "order",groupId = "group-b")
	public void processPaymentAndSendMail(com.dyashin.orderservice.dto.OrderRequestDTO orderRequest) {
		log.info("PaymentService :: processPaymentAndSendMail()");
        System.out.println(orderRequest.getEmail());

		 processPayment(orderRequest).map(paymentResponse -> {
			log.info("[{}] Payment processed for productId: {} with status: {}", orderRequest.getProductId(),
					paymentResponse.getPaymentStatus());

			// Call Notification Service (synchronous Feign)
			OrderResponseDTO notificationResponse = feignService.getNotificationMessage(orderRequest,
					paymentResponse.getOrderId());
			log.info("[{}] Notification received: {}", notificationResponse.getNotificationStatus());

			// Add notification details to payment response
			paymentResponse.setNotificationStatus(notificationResponse.getNotificationStatus());
			paymentResponse.setMessage(notificationResponse.getMessage());

			log.info("[{}] Final response prepared for orderId: {}", paymentResponse.getOrderId());

			return paymentResponse;
		}).doOnError(error -> log.error("[{}] Error processing payment: {}", error.getMessage()));
	}

	public Mono<OrderResponseDTO> getInventoryByIdAsync(OrderRequestDTO request) {
        log.info("PaymentService :: getInventoryByIdAsync()");

        com.dyashin.notificationservice.dto.OrderRequestDTO noti=new com.dyashin.notificationservice.dto.OrderRequestDTO();
        BeanUtils.copyProperties(noti,request);


		return webClient.build().post().uri("http://INVENTORYSERVICE:8082/inventory/lockProduct").bodyValue(request).retrieve()
				.bodyToMono(OrderResponseDTO.class)
				.doOnNext(inventory -> System.out
						.println("Fetched inventory async for productId: " + inventory.getProductId()))
				.doOnError(error -> System.err.println("Error fetching inventory: " + error.getMessage()));
	}

}
