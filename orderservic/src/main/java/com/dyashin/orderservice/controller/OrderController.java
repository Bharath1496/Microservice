package com.dyashin.orderservice.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.dyashin.orderservice.dto.OrderRequestDTO;
import com.dyashin.orderservice.dto.OrderResponseDTO;
import com.dyashin.orderservice.response.AppResponse;
import com.dyashin.orderservice.service.OrderService;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import reactor.core.publisher.Mono;
import reactor.core.publisher.MonoSink;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    
    

    private static final Logger log = LogManager.getLogger(OrderController.class);

    /**
     * Endpoint to place an order.
     */
    @PostMapping("")
    @CircuitBreaker(name = "orderServiceCB",fallbackMethod = "getFallbackResponse")
    public ResponseEntity<Mono<AppResponse>> placeOrder(@RequestBody OrderRequestDTO request) {
        log.info("OrderController :: placeOrder()");

        Mono<AppResponse> responseMono = orderService.placeOrder(request)
                .map(orderResponse -> {
                    AppResponse response = new AppResponse();
                    response.setMessage("Order placed successfully");
                    response.setData(orderResponse);
                    response.setSuccess(true);
                    return response;
                })
                .onErrorResume(e -> {
                    AppResponse response = new AppResponse();
                    response.setMessage("Failed to place order: " + e.getMessage());
                    response.setData(null);
                    response.setSuccess(false);
                    return Mono.just(response);
                });

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(responseMono);
    }
    
    public Mono<AppResponse> getFallbackResponse(Exception e){
    	log.info("OrderController::getFallbackResponse()");
    	AppResponse response=AppResponse.builder()
    			.data(null)
    			.isSuccess(false)
    			.message("Something went wrong , please try again after some time")
    			.build();
    	return Mono.just(response);
    	
    }

    /**
     * Endpoint to get all products.
     */
    @GetMapping("")
    @CircuitBreaker(name = "orderServiceCB",fallbackMethod = "getFallbackResponse")
    public ResponseEntity<AppResponse> getAllProducts() {
        log.info("OrderController :: getAllProducts()");
        List<OrderResponseDTO> products = orderService.getAllProducts();

        AppResponse response = new AppResponse();
        response.setMessage("Products fetched successfully");
        response.setData(products);
        response.setSuccess(true);

        return ResponseEntity.ok(response);
    }
}
