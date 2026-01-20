package com.dyashin.orderservice.service;

import java.util.List;
import java.util.UUID;

import javax.management.RuntimeErrorException;

import org.springframework.beans.BeanUtils;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import com.dyashin.orderservice.dto.OrderRequestDTO;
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

    private final WebClient.Builder webClientBuilder;
    private final RestTemplate restTemplate;
    private final CartRepository repository;

    public Mono<OrderResponseDTO> placeOrder(OrderRequestDTO request) {
        log.info("OrderService :: placeOrder()");

        return checkInventoryAndPay(request)
            .map(paymentStatus -> OrderResponseDTO.builder()
                .orderId(paymentStatus.getOrderId())
                .productId(request.getProductId())
                .productName(request.getProductName())
                .quantity(request.getQuantity())
                .price(paymentStatus.getPrice())
                .discountPrice(paymentStatus.getDiscountPrice())
                .orderStatus("OrderConfirmed")
                .inventoryStatus("Product available")
                .paymentStatus(paymentStatus.getPaymentStatus())
                .notificationStatus(paymentStatus.getNotificationStatus())
                .message(paymentStatus.getMessage())
                .build());
    }

    public Mono<OrderResponseDTO> checkInventoryAndPay(OrderRequestDTO request) {
        log.info("OrderService :: checkInventoryAndPay()");

        return webClientBuilder.build()
            .post()
            .uri("http://INVENTORYSERVICE/inventory/check")
            .bodyValue(request)
            .retrieve()
            .bodyToMono(Cart.class)
            .flatMap(response -> Mono.fromCallable(() -> {
                Cart cart = new Cart();
                cart.setProductId((long)request.getProductId());
                BeanUtils.copyProperties(response, cart);
                repository.save(cart);
                return cart;
            }))
            .flatMap(cart -> webClientBuilder.build()
                .post()
                .uri("http://PAYMENTSERVICE/payment/process")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(OrderResponseDTO.class))
            .doOnNext(resp -> log.info("Payment processed successfully: {}", resp))
            .doOnError(e -> log.error("Error processing payment: {}", e.getMessage(), e));
    }

    public List<OrderResponseDTO> getAllProducts() {
        log.info("OrderService :: getAllProducts()");

        String traceId = UUID.randomUUID().toString();
        log.info("TraceId - {}", traceId);

        String inventoryUrl = "http://INVENTORYSERVICE/inventory/getAllProducts";

        List<OrderResponseDTO> response = restTemplate
            .exchange(inventoryUrl, HttpMethod.GET, null,
                new ParameterizedTypeReference<List<OrderResponseDTO>>() {})
            .getBody();

        log.info("Received {} products from Inventory Service", response.size());
        return response;
    }
}
