package com.dyashin.inventoryservice.controller;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;



import com.dyashin.inventoryservice.dto.OrderDTO;
import com.dyashin.inventoryservice.dto.OrderResponseDTO;
import com.dyashin.inventoryservice.service.InventorySrvice;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventorySrvice inventoryService;
    
    private static final Logger log = LogManager.getLogger(InventoryController.class);

    

    /**
     * Add a new item to the inventory
     */
    @PostMapping("/addItem")
    @CircuitBreaker(name = "inventoryServiceCB",fallbackMethod = "getFallbackMethod")
    public ResponseEntity<String> addItemToInventory(@RequestBody OrderDTO orderRequest) {
        log.info(" InventoryController :: addItemToInventory() ");

        String inventory = inventoryService.addItem(orderRequest);
        log.info(" Product added successfully: {}", inventory);

        return new ResponseEntity<>(inventory, HttpStatus.CREATED);
    }

    /**
     * Check if a product is available and then process payment
     * Includes correlation ID for tracing cross-service requests
     */
    @PostMapping("/check")
    @CircuitBreaker(name = "inventoryServiceCB",fallbackMethod = "getFallbackMethod")
    public OrderResponseDTO checkInventory(@RequestBody OrderDTO orderRequest) {
        log.info(" InventoryController :: checkInventory() ");
        String traceId = UUID.randomUUID().toString();

        OrderResponseDTO inventoryStatus = inventoryService.checkItemInInventory(orderRequest);
        log.info(" Inventory check complete. Status: {}", inventoryStatus);
        
        return inventoryStatus;
    }


    /**
     * Get all available products from inventory
     */
    @GetMapping("/getAllProducts")
    @CircuitBreaker(name = "inventoryServiceCB",fallbackMethod = "getFallbackMethod")
    public ResponseEntity<List<OrderDTO>> displayInventory() {
        log.info(" InventoryController :: displayInventory() ");
        String traceId = UUID.randomUUID().toString();

        List<OrderDTO> productList = inventoryService.getAllProducts();
        log.info("Total products found: {}", productList.size());

        return ResponseEntity.ok(productList);
    }
    
    @PostMapping("/lockProduct")
    @CircuitBreaker(name = "inventoryServiceCB",fallbackMethod = "getFallbackMethod")
    public OrderResponseDTO getProduct(@RequestBody OrderDTO paymentRequest) {
        log.info(" InventoryController :: getProduct() ");

    	OrderResponseDTO inventoryResponce= inventoryService.getproductForPayment(paymentRequest);
    	return inventoryResponce;
    	
    }
    
 // Fallback for addItemToInventory (returns ResponseEntity<String>)
    public ResponseEntity<String> getFallbackaddItemToInventory(OrderDTO orderRequest, Throwable t) {
        log.error("Fallback triggered for addItemToInventory: {}", t.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Inventory service is currently unavailable. Please try again later.");
    }

    // Fallback for checkInventory and lockProduct (returns OrderResponseDTO)
    public OrderResponseDTO getFallbackcheckInventory(OrderDTO orderRequest, Throwable t) {
        log.error("Fallback triggered for checkInventory/lockProduct: {}", t.getMessage());

        return OrderResponseDTO.builder()
                .orderId(null)
                .productId(orderRequest.getProductId())
                .productName(orderRequest.getProductName())
                .quantity(orderRequest.getQuantity())
                .orderStatus("FAILED")
                .inventoryStatus("Inventory service unavailable")
                .paymentStatus("PENDING")
                .notificationStatus("PENDING")
                .message("Inventory service is down. Please try again later.")
                .build();
    }

    // Fallback for displayInventory (returns ResponseEntity<List<OrderDTO>>)
    public ResponseEntity<List<OrderDTO>> getFallbackdisplayInventory(Throwable t) {
        log.error("Fallback triggered for displayInventory: {}", t.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.emptyList());
    }

    
}
