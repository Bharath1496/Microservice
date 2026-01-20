package com.dyashin.paymentservice.service;

import java.time.LocalDateTime;
import java.util.UUID;

import com.dyashin.baselayer.entity.Transaction;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.dyashin.baselayer.dto.OrderRequestDTO;
import com.dyashin.paymentservice.dto.OrderResponseDTO;
import com.dyashin.paymentservice.exception.PaymentProcessingException;
import com.dyashin.paymentservice.feing.FeignService;
import com.dyashin.paymentservice.repository.PaymentRepository;
import com.dyashin.paymentservice.util.CouponUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import reactor.core.publisher.Mono;

/**
 * Handles payment processing logic including inventory check, payment simulation,
 * transaction persistence, and notification service integration.
 */
@Service
@Log4j2
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repository;
    private final WebClient webClient;
    private final FeignService feignService;
    private final RabbitTemplate rabbitTemplet;

    @Value("${notification.exchange}")
    private String notificationExchange;

    @Value("${notification.routingkey}")
    private String notificationRoutingKey;

    /**
     * Fetch inventory asynchronously for a given order.
     */
    public Mono<OrderResponseDTO> getInventoryByIdAsync(OrderRequestDTO request) {
        return webClient.post()
                .uri("http://inventoryservice:8080/inventory/lockProduct")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(OrderResponseDTO.class)
                .doOnNext(inventory -> log.info("Fetched inventory async for productId={}", inventory.getProductId()))
                .doOnError(error -> log.error("Error fetching inventory: {}", error.getMessage()));
    }

    /**
     * Consumer for RabbitMQ order queue.
     * Processes payment and forwards transaction to notification queue.
     */
    @RabbitListener(queues = "${payment.queue}")
    public void consumeOrderQueue(OrderRequestDTO request) {
        log.info("PaymentService :: consumeOrderQueue()");

        getInventoryByIdAsync(request)
                .doOnNext(response -> processPaymentLogic(request, response))
                .doOnError(error -> log.error("Error processing payment queue: {}", error.getMessage()))
                .block(); // Blocking here is acceptable for queue processing
    }

    /**
     * Core payment logic for processing payment and sending notification.
     */
    private void processPaymentLogic(OrderRequestDTO request, OrderResponseDTO response) {
        try {
            double discountedPrice = CouponUtil.costReductionOnCoupon(
                    request.getCouponCode(), request.getPrice(), request.getQuantity());

            log.info("Discount applied | discountedPrice={}", discountedPrice);

            // Simulate payment steps
            for (int step = 1; step <= 3; step++) {
                log.info("Payment processing step {}/3", step);
                Thread.sleep(100);
            }

            Long orderId = (long) CouponUtil.getOrderId();
            Transaction transaction = Transaction.builder()
                    .orderId(orderId)
                    .productId(response.getProductId())
                    .productName(response.getProductName())
                    .email(request.getEmail())
                    .quantity(response.getQuantity())
                    .price(response.getPrice())
                    .discountPrice(discountedPrice)
                    .time(LocalDateTime.now())
                    .build();

            repository.save(transaction);
            log.info("Transaction saved | orderId={}", orderId);

            rabbitTemplet.convertAndSend(notificationExchange, notificationRoutingKey, transaction);
            log.info("Payment successful, forwarded to notification service");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new PaymentProcessingException("Payment interrupted", e);
        } catch (Exception e) {
            throw new PaymentProcessingException("Failed to process payment or send notification", e);
        }
    }

    /**
     * Process payment asynchronously and return payment response.
     */
    public Mono<OrderResponseDTO> processPayment(OrderRequestDTO orderRequest) {
        log.info("PaymentService :: processPayment()");
        String traceId = UUID.randomUUID().toString();

        return getInventoryByIdAsync(orderRequest)
                .map(response -> {
                    double discountedPrice = CouponUtil.costReductionOnCoupon(
                            orderRequest.getCouponCode(), orderRequest.getPrice(), orderRequest.getQuantity());

                    log.info("TraceId={} | Discounted Price={}", traceId, discountedPrice);

                    try {
                        Long orderId = (long) CouponUtil.getOrderId();
                        Transaction transaction = Transaction.builder()
                                .orderId(orderId)
                                .productId(response.getProductId())
                                .productName(response.getProductName())
                                .email(orderRequest.getEmail())
                                .quantity(response.getQuantity())
                                .price(response.getPrice())
                                .discountPrice(discountedPrice)
                                .time(LocalDateTime.now())
                                .build();

                        repository.save(transaction);
                        log.info("TraceId={} | Transaction saved | orderId={}", traceId, orderId);

//                        return OrderResponseDTO.builder()
//                                .orderId(orderId)
//                                .paymentStatus("Payment completed")
//                                .price(response.getPrice())
//                                .discountPrice(discountedPrice)
//                                .build();
                        return null;

                    } catch (Exception e) {
                        throw new PaymentProcessingException("Failed to save transaction", e);
                    }
                });
    }

    /**
     * Process payment and send notification via Feign client.
     */
    public Mono<OrderResponseDTO> processPaymentAndSendMail(OrderRequestDTO orderRequest) {
        log.info("PaymentService :: processPaymentAndSendMail()");

        return processPayment(orderRequest)
                .map(paymentResponse -> {
                    log.info("Payment processed for productId={} | status={}",
                            orderRequest.getProductId(), paymentResponse.getPaymentStatus());

                    // Send notification
                    OrderResponseDTO notification = feignService.getNotificationMessage(orderRequest,
                            paymentResponse.getOrderId());

                    paymentResponse.setNotificationStatus(notification.getNotificationStatus());
                    paymentResponse.setMessage(notification.getMessage());

                    log.info("Final response prepared | orderId={}", paymentResponse.getOrderId());
                    return paymentResponse;
                })
                .doOnError(error -> log.error("Error processing payment: {}", error.getMessage()));
    }
}
