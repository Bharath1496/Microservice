package com.dyashin.inventoryservice.controller;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import com.dyashin.inventoryservice.service.CacheInspectionService;
import com.dyashin.orderservice.dto.OrderRequestDTO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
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
    private final CacheInspectionService cacheInspectionService;
    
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
    public OrderResponseDTO checkInventory(@RequestBody OrderRequestDTO orderRequest) {
        log.info(" InventoryController :: checkInventory() ");
        String traceId = UUID.randomUUID().toString();

        inventoryService.checkItemInInventory(orderRequest);
        OrderResponseDTO inventoryStatus =  new OrderResponseDTO();
        BeanUtils.copyProperties(orderRequest,inventoryStatus);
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

    @GetMapping("/getCache/{name}")
    public void getCacheData(@PathVariable String name){
        log.info("inventoryController :: getCacheData() ");
        cacheInspectionService.getCache(name);
    }

    @PutMapping("/updateItem")
    @CircuitBreaker(name = "inventoryServiceCB",fallbackMethod = "getFallbackaddItemToInventory")
    public ResponseEntity<String> updateItemInInventory(@RequestBody OrderDTO updateRequest) {
        log.info(" InventoryController :: updateItemInInventory() ");

        String result = inventoryService.updateItem(updateRequest);
        log.info(" Product updated successfully: {}", result);

        return new ResponseEntity<>(result, HttpStatus.OK);
    }


    @DeleteMapping("/deleteItem/{productId}")
    @CircuitBreaker(name = "inventoryServiceCB",fallbackMethod = "getFallbackdeleteItem")
    public ResponseEntity<String> deleteItemFromInventory(@PathVariable int productId) {
        log.info(" InventoryController :: deleteItemFromInventory() ");

        String result = inventoryService.deleteItem(productId);
        log.info(" Product deleted successfully: {}", result);

        return new ResponseEntity<>(result, HttpStatus.OK);
    }
    
 // Fallback for addItemToInventory (returns ResponseEntity<String>)
    public ResponseEntity<String> getFallbackaddItemToInventory(OrderDTO orderRequest, Throwable t) {
        log.error("Fallback triggered for addItemToInventory: {}", t.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body("Inventory service is currently unavailable. Please try again later.");
    }


    // Fallback for displayInventory (returns ResponseEntity<List<OrderDTO>>)
    public ResponseEntity<List<OrderDTO>> getFallbackdisplayInventory(Throwable t) {
        log.error("Fallback triggered for displayInventory: {}", t.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.emptyList());
    }

    
}
