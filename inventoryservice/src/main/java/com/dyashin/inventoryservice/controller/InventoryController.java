package com.dyashin.inventoryservice.controller;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import com.dyashin.inventoryservice.service.InventoryService;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;

import com.dyashin.inventoryservice.dto.OrderDTO;
import com.dyashin.inventoryservice.dto.OrderResponseDTO;

/**
 * Controller for handling inventory-related operations.
 */
@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private static final Logger LOGGER = LogManager.getLogger(InventoryController.class);
    private final InventoryService inventoryService;

    /**
     * Adds a new product item to the inventory.
     */
    @PostMapping("/addItem")
    @PreAuthorize("hasRole('ADMIN')")
    @CircuitBreaker(name = "inventoryServiceCB", fallbackMethod = "getFallbackAddItemToInventory")
    public ResponseEntity<String> addItemToInventory(@RequestBody OrderDTO orderRequest) {
        LOGGER.info("Adding new item to inventory for productId: {}", orderRequest.getProductId());
        String result = inventoryService.addItem(orderRequest);
        LOGGER.info("Product added successfully: {}", result);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    /**
     * Checks if a product is available in inventory.
     */
    @PostMapping("/check")
    @CircuitBreaker(name = "inventoryServiceCB", fallbackMethod = "getFallbackCheckInventory")
    public OrderResponseDTO checkInventory(@RequestBody OrderDTO orderRequest) {
        String traceId = UUID.randomUUID().toString();
        LOGGER.info("[TraceID: {}] Checking inventory for productId: {}", traceId, orderRequest.getProductId());
        OrderResponseDTO inventoryStatus = inventoryService.checkItemInInventory(orderRequest);
        LOGGER.info("[TraceID: {}] Inventory check complete. Status: {}", traceId, inventoryStatus.getInventoryStatus());
        return inventoryStatus;
    }

    /**
     * Fetches all products currently available in inventory.
     */
    @GetMapping("/getAllProducts")
    @CircuitBreaker(name = "inventoryServiceCB", fallbackMethod = "getFallbackDisplayInventory")
    public ResponseEntity<List<OrderDTO>> displayInventory() {
        LOGGER.info("Fetching all products from inventory.");
        List<OrderDTO> productList = inventoryService.getAllProducts();
        LOGGER.info("Total products found: {}", productList.size());
        return ResponseEntity.ok(productList);
    }

    /**
     * Locks product for payment process.
     */
    @PostMapping("/lockProduct")
    @CircuitBreaker(name = "inventoryServiceCB", fallbackMethod = "getFallbackMethod")
    public OrderResponseDTO getProduct(@RequestBody OrderDTO paymentRequest) {
        LOGGER.info("Locking product for payment, productId: {}", paymentRequest.getProductId());
        return inventoryService.getProductForPayment(paymentRequest);
    }

    // ------------------ Fallback Methods ------------------

    public ResponseEntity<String> getFallbackAddItemToInventory(OrderDTO orderRequest, Throwable t) {
        LOGGER.error("Fallback triggered for addItemToInventory - productId: {}, error: {}",
                orderRequest.getProductId(), t.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Inventory service is currently unavailable. Please try again later.");
    }

    public OrderResponseDTO getFallbackCheckInventory(OrderDTO orderRequest, Throwable t) {
        LOGGER.error("Fallback triggered for checkInventory - productId: {}, error: {}",
                orderRequest.getProductId(), t.getMessage());
        return buildFallbackOrderResponse(orderRequest, "Inventory service unavailable");
    }

    public OrderResponseDTO getFallbackMethod(OrderDTO orderRequest, Throwable t) {
        LOGGER.error("Fallback triggered for lockProduct - productId: {}, error: {}",
                orderRequest.getProductId(), t.getMessage());
        return buildFallbackOrderResponse(orderRequest, "Inventory service unavailable");
    }

    public ResponseEntity<List<OrderDTO>> getFallbackDisplayInventory(Throwable t) {
        LOGGER.error("Fallback triggered for displayInventory: {}", t.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.emptyList());
    }

    // Helper to create consistent fallback responses
    private OrderResponseDTO buildFallbackOrderResponse(OrderDTO orderRequest, String message) {
        OrderResponseDTO response = new OrderResponseDTO();
        response.setOrderId(null);
        response.setProductId(orderRequest.getProductId());
        response.setProductName(orderRequest.getProductName());
        response.setQuantity(orderRequest.getQuantity());
        response.setOrderStatus("FAILED");
        response.setInventoryStatus(message);
        response.setPaymentStatus("PENDING");
        response.setNotificationStatus("PENDING");
        response.setMessage("Inventory service is down. Please try again later.");
        return response;
    }
}
