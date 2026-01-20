package com.dyashin.orderservice.service;

import java.util.List;
import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import com.dyashin.baselayer.dto.OrderRequestDTO;
import com.dyashin.orderservice.dto.OrderResponseDTO;
import com.dyashin.orderservice.entity.Cart;
import com.dyashin.orderservice.repository.CartRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderService {

	private final RestTemplate restTemplate;
	private final WebClient webClient;
	private final CartRepository repository;
	private final RabbitTemplate rabbitTemplate;
	@Value("${order.exchange}")
	private String exchange;

	@Value("${order.routingkey}")
	private String routingKey;

	/**
	 * Place an order by calling the Inventory microservice for stock and payment.
	 */
	public Mono<OrderResponseDTO> placeOrder(OrderRequestDTO request) {
		log.info("OrderService :: placeOrder()");

        Mono<OrderResponseDTO> responseMono;
        return responseMono = checkInventoryAndPay(request).map(paymentStatus -> OrderResponseDTO
				.builder().orderId(paymentStatus.getOrderId()).productId(request.getProductId())
				.productName(request.getProductName()).quantity(request.getQuantity()).price(paymentStatus.getPrice())
				.discountPrice(paymentStatus.getDiscountPrice()).orderStatus("OrderConfirmed")
				.inventoryStatus("product is availebele").paymentStatus(paymentStatus.getPaymentStatus())
				.notificationStatus(paymentStatus.getNotificationStatus()).message(paymentStatus.getMessage()).build());
        
	}

	public Mono<OrderResponseDTO> checkInventoryAndPay(OrderRequestDTO request) {
		log.info("OrderService :: checkInventoryAndPay()");
		return webClient.post().uri("http://localhost:8082/inventory/check").bodyValue(request).retrieve()
				.bodyToMono(Cart.class).flatMap(response -> {

					Cart cart = new Cart();
					BeanUtils.copyProperties(response, cart);

					repository.save(cart);

					System.out.println("product added to cart productId: " + response.getProductId());

					// payment service AFTER inventory succeeds
					return webClient.post().uri("http://localhost:8083/payment/process").bodyValue(request).retrieve()
							.bodyToMono(OrderResponseDTO.class);
				}).doOnNext(resp -> log.info("Payment processed successfully: {}", resp))
				.doOnError(e -> log.error("Error processing payment: {}", e.getMessage(), e));
	}

	/**
	 * Retrieve all products from Inventory microservice.
	 */
	public List<OrderResponseDTO> getAllProducts(String token) {
		log.info("OrderService :: getAllProducts()");

		String traceId = UUID.randomUUID().toString();
		log.info("TraceId - {}", traceId);

		String inventoryUrl = "http://inventoryservice:8080/inventory/getAllProducts";
		log.info(" Calling Inventory Service: {}, {}", traceId, inventoryUrl);
		
		HttpHeaders headers = new HttpHeaders();
	    headers.set("Authorization", "Bearer " + token);

	    HttpEntity<String> entity = new HttpEntity<>(headers);

	    List<OrderResponseDTO> response = restTemplate.exchange(
	            inventoryUrl,
	            HttpMethod.GET,
	            entity,
	            new ParameterizedTypeReference<List<OrderResponseDTO>>() {}
	    ).getBody();
		

		log.info(" Received {} products from Inventory Service", traceId, response.size());
		return response;
	}

	
	/*
	 * place order based on queue using rabbitmq
	 * 
	 * producer OrderService - consumer InventoryService
	 */
	public String placeOrderInQueue(OrderRequestDTO request) {
		log.info("OrderService:: placeOrder()");

		rabbitTemplate.convertAndSend(exchange, routingKey, request);

		return "order placed succefully and added to cart";

	}
}
