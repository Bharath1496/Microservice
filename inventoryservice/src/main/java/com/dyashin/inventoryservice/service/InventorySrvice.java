package com.dyashin.inventoryservice.service;


import java.util.List;
import java.util.stream.Collectors;

import com.dyashin.inventoryservice.entity.Cart;
import com.dyashin.inventoryservice.repository.CartRepository;
import com.dyashin.orderservice.dto.OrderRequestDTO;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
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
    private final CartRepository cartRepository;

    private static final Logger log = LogManager.getLogger(InventorySrvice.class);
    private final KafkaTemplate<String, com.dyashin.notificationservice.dto.OrderRequestDTO> kafkaTemplate;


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
    @KafkaListener(topics = "order",groupId = "group-a")
    public void checkItemInInventory(OrderRequestDTO orderRequest) {
        log.info("InventorySrvice :: checkItemInInventory()");
        log.info("Parameters - orderRequest: {}", orderRequest);

        Inventory inventory = repository.findById(orderRequest.getProductId())
                .orElseThrow(() -> new ProductNotFoundException(
                        "The product " + orderRequest.getProductName() + " is not in the inventory"));

        if (inventory.getStock() >= orderRequest.getQuantity()) {
            inventory.setStock(inventory.getStock() - orderRequest.getQuantity());
            repository.save(inventory);
            log.info("Stock updated successfully for productId: {}", orderRequest.getProductId());
            
            com.dyashin.notificationservice.dto.OrderRequestDTO orderResponse =new com.dyashin.notificationservice.dto.OrderRequestDTO();
            BeanUtils.copyProperties(inventory, orderResponse);
            orderResponse.setQuantity(orderRequest.getQuantity());

            Cart cart = new Cart();
            cart.setProductId((long)orderRequest.getProductId());
            BeanUtils.copyProperties(orderResponse, cart);
               cartRepository.save(cart);

               System.out.println(orderResponse.getProductName());
               kafkaTemplate.send("notification",1,null,orderResponse)
                       .thenAccept(response->{
                           log.info("product is availeble and added to cart");
                       })
                       .exceptionally(ex->{
                           log.error("error occured while pushing to notification topic");
                           throw new RuntimeException(ex);
                       });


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
@Cacheable(value = "products" , key = "#inventory")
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

    @CachePut(value = "products",key = "#inventory")
    public String updateItem(OrderDTO updateRequest) {
        log.info("InventorySrvice :: updateItem()");

        Inventory existingInventory = repository.findById(updateRequest.getProductId())
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product with ID " + updateRequest.getProductId() + " not found for update."));

        // Update fields: only updating stock and price for simplicity
        existingInventory.setStock((long) updateRequest.getQuantity());
        existingInventory.setPrice(updateRequest.getPrice());
        existingInventory.setProductName(updateRequest.getProductName());

        repository.save(existingInventory);
        log.info("Product updated successfully for ID: {}", updateRequest.getProductId());

        return "product updated successfully";
    }

    @CacheEvict(value = "products",key = "#inventory")
    public String deleteItem(int productId) {
        log.info("InventorySrvice :: deleteItem()");

        Inventory inventoryToDelete = repository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product with ID " + productId + " not found for deletion."));

        repository.delete(inventoryToDelete);
        log.info("Product deleted successfully for ID: {}", productId);

        return "product deleted successfully";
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
