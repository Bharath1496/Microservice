package com.dyashin.orderservice.controller;

import java.util.List;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.dyashin.baselayer.dto.OrderRequestDTO;
import com.dyashin.orderservice.dto.OrderResponseDTO;
import com.dyashin.orderservice.response.AppResponse;
import com.dyashin.orderservice.service.OrderService;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    private static final Logger log = LogManager.getLogger(OrderController.class);

    
    @PostMapping("")
    @PreAuthorize("hasRole('USER')or hasRole('ADMIN')")
    @CircuitBreaker(name = "orderServiceCB",fallbackMethod = "getFallbackResponse")
    public ResponseEntity<AppResponse> placeOrder(@RequestBody OrderRequestDTO request) {
        log.info("OrderController :: placeOrder()");
          String confirmed=   orderService.placeOrderInQueue(request);
          
          AppResponse response= AppResponse.builder()
        		  .message(confirmed)
        		  .data(request)
        		  .isSuccess(true)
        		  .build();
          return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);

        
    }


    public Mono<AppResponse> getFallbackResponse(Exception e){
        log.info("OrderController::getFallbackResponse()");
        AppResponse response=AppResponse.builder()
                .data(null)
                .isSuccess(false)
                .message("Something went wrong , please try again after some time"+e.getMessage())
                .build();
        return Mono.just(response);

    }

    /**
     * Endpoint to get all products.
     */
    @GetMapping("")
    @PreAuthorize("hasRole('USER')or hasRole('ADMIN')")
    @CircuitBreaker(name = "orderServiceCB",fallbackMethod = "getFallbackResponse")
    public ResponseEntity<AppResponse> getAllProducts(@RequestHeader("Authorization") String authHeader) {
        log.info("OrderController :: getAllProducts()");
        String token = authHeader.replace("Bearer ", "");
        List<OrderResponseDTO> products = orderService.getAllProducts(token);

        AppResponse response = new AppResponse();
        response.setMessage("Products fetched successfully");
        response.setData(products);
        response.setSuccess(true);

        return ResponseEntity.ok(response);
    }
}
