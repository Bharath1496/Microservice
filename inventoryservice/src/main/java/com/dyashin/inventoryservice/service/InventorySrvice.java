package com.dyashin.inventoryservice.service;


import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.dyashin.inventoryservice.dto.OrderDTO;
import com.dyashin.inventoryservice.dto.OrderResponseDTO;
import com.dyashin.inventoryservice.entity.Inventory;
import com.dyashin.inventoryservice.exception.ProductNotFoundException;
import com.dyashin.inventoryservice.repository.InventoryRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;


@Service
@RequiredArgsConstructor
public class InventorySrvice {

    private final WebClient webClient;

    private final InventoryRepository repository;

    private static final Logger log = LogManager.getLogger(InventorySrvice.class);


    /**
     * Add a new product to the inventory
     */
    public 	String addItem(OrderDTO orderRequest) {
        log.info("InventorySrvice :: addItem()");
        log.info("Received InventoryRequest: {}", orderRequest);

        Inventory inventory = new Inventory();
        BeanUtils.copyProperties(orderRequest, inventory);

        Inventory savedInventory = repository.save(inventory);
        log.info("Product saved successfully with ID: {}", savedInventory.getProductId());

        return "product saved succesfully";
    }

    /**
     * Check item availability and update stock
     */
    public OrderResponseDTO checkItemInInventory(OrderDTO orderRequest) {
        log.info("InventorySrvice :: checkItemInInventory()");
        log.info("Parameters - orderRequest: {}", orderRequest);

        Inventory inventory = repository.findById(orderRequest.getProductId())
                .orElseThrow(() -> new ProductNotFoundException(
                        "The product " + orderRequest.getProductName() + " is not in the inventory"));

        if (inventory.getStock() >= orderRequest.getQuantity()) {
            inventory.setStock(inventory.getStock() - orderRequest.getQuantity());
            repository.save(inventory);
            log.info("Stock updated successfully for productId: {}", orderRequest.getProductId());
            
            OrderResponseDTO orderResponse =new OrderResponseDTO();
            BeanUtils.copyProperties(inventory, orderResponse);
            orderResponse.setQuantity(orderRequest.getQuantity());

            return orderResponse;
        } else {
            log.warn("Insufficient stock for productId: {} (requested={}, available={})",
                    orderRequest.getProductId(), orderRequest.getQuantity(), inventory.getStock());
            throw new ProductNotFoundException("Product out of stock");
        }
    }

    /**
     * Fetch product details by ID
     */
    public Inventory getProductById(int productId) {
        log.info("InventorySrvice :: getProductById()");
        log.info("Parameters - productId: {}", productId);

        return repository.findById(productId)
                .orElseThrow(() -> {
                    log.error("Product with ID {} not found", productId);
                    return new ProductNotFoundException("Product not found");
                });
    }

    /**
     * Fetch all products from inventory
     */
    public List<OrderDTO> getAllProducts() {
        log.info("InventorySrvice :: getAllProducts()");
        List<Inventory> inventoryProducts = repository.findAll();
        log.info("Total products found: {}", inventoryProducts.size());

        return inventoryProducts.stream()
                .map(product -> {
                    OrderDTO dto = new OrderDTO();
                    BeanUtils.copyProperties(product, dto);
                 
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * Call the Payment Service to process payment
     * External service calls should always have robust logging and error handling
     */
    public Mono<OrderResponseDTO> processPayment(OrderDTO orderRequest) {
        log.info("InventorySrvice :: processPayment()");
        log.info("Initiating payment process for productId: {}", orderRequest.getProductId());

        double price = getProductById(orderRequest.getProductId()).getPrice();
        OrderDTO request = new OrderDTO();
        BeanUtils.copyProperties(orderRequest, request);
        request.setPrice(price);
                

        log.info("Prepared PaymentRequest for external call: {}", request);

        // External Service Call (Payment Service)
        return webClient.post()
                .uri("http://localhost:8083/payment/process")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(OrderResponseDTO.class)
                .doOnNext(response -> log.info("Payment processed successfully. Response: {}", response))
                .doOnError(e -> {
                    // Only catch/log here, global exception handler will take care of response
                    log.error("Error calling Payment Service: {}", e.getMessage(), e);
                });
    }

    @Transactional
	public OrderResponseDTO getproductForPayment(OrderDTO paymentRequest) {
	 Inventory product =	repository.findByIdAndLock(paymentRequest.getProductId()).orElseThrow( () -> {
                 log.error("Product with ID {} not found", paymentRequest.getProductId());
                 return new ProductNotFoundException("Product not found may be out of stock ");
             }
			 );
	 if(paymentRequest.getQuantity()<=product.getStock()) {
		 
		 product.setStock(product.getStock()-paymentRequest.getQuantity());
		 
		 OrderResponseDTO inventoryResponse=new OrderResponseDTO();
		 BeanUtils.copyProperties(product, inventoryResponse);
		 inventoryResponse.setCoupons(product.getCoupons().get(0).toString());
		 return inventoryResponse;
	 }else {
		 throw new ProductNotFoundException("out of stock "); 
	 }
	 
	
			
		
		
	}
}
