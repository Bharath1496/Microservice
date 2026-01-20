package com.dyashin.inventoryservice.service;

import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.dyashin.baselayer.dto.OrderRequestDTO;
import com.dyashin.inventoryservice.dto.OrderDTO;
import com.dyashin.inventoryservice.dto.OrderResponseDTO;
import com.dyashin.inventoryservice.entity.Cart;
import com.dyashin.inventoryservice.entity.Inventory;
import com.dyashin.inventoryservice.exception.ProductNotFoundException;
import com.dyashin.inventoryservice.repository.CartRepository;
import com.dyashin.inventoryservice.repository.InventoryRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private static final Logger log = LogManager.getLogger(InventoryService.class);

    private final WebClient webClient;
    private final InventoryRepository repository;
    private final CartRepository cartRepository;
    private final RabbitTemplate rabbitTemplate;

    @Value("${payment.exchange}")
    private String paymentExchange;

    @Value("${payment.routingkey}")
    private String paymentRoutingKey;

    /**
     * Add a new product to inventory
     */
    public String addItem(OrderDTO orderRequest) {
        log.info("addItem() - Adding product: {}", orderRequest);

        Inventory inventory = new Inventory();
        BeanUtils.copyProperties(orderRequest, inventory);
        Inventory savedInventory = repository.save(inventory);

        log.info("Product saved with ID: {}", savedInventory.getProductId());
        return "Product saved successfully";
    }

    /**
     * Check item availability and update stock
     */
    public OrderResponseDTO checkItemInInventory(OrderDTO orderRequest) {
        log.info("checkItemInInventory() - Checking availability for: {}", orderRequest);

        Inventory inventory = repository.findById(orderRequest.getProductId())
                .orElseThrow(() -> new ProductNotFoundException(
                        "Product " + orderRequest.getProductName() + " not found in inventory"));

        if (inventory.getStock() < orderRequest.getQuantity()) {
            log.warn("Insufficient stock for productId: {} (requested={}, available={})",
                    orderRequest.getProductId(), orderRequest.getQuantity(), inventory.getStock());
            throw new ProductNotFoundException("Product out of stock");
        }

        inventory.setStock(inventory.getStock() - orderRequest.getQuantity());
        repository.save(inventory);
        log.info("Stock updated successfully for productId: {}", orderRequest.getProductId());

        OrderResponseDTO orderResponse = new OrderResponseDTO();
        BeanUtils.copyProperties(inventory, orderResponse);
        orderResponse.setQuantity(orderRequest.getQuantity());
        return orderResponse;
    }

    /**
     * Fetch product details by ID
     */
    public Inventory getProductById(int productId) {
        log.info("getProductById() - Fetching product with ID: {}", productId);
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
        log.info("getAllProducts() - Fetching all products");
        List<Inventory> products = repository.findAll();
        log.info("Total products found: {}", products.size());

        return products.stream().map(product -> {
            OrderDTO dto = new OrderDTO();
            BeanUtils.copyProperties(product, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * Process payment by calling external Payment Service
     */
    public Mono<OrderResponseDTO> processPayment(OrderDTO orderRequest) {
        log.info("processPayment() - Initiating payment for productId: {}", orderRequest.getProductId());

        double price = getProductById(orderRequest.getProductId()).getPrice();
        OrderDTO request = new OrderDTO();
        BeanUtils.copyProperties(orderRequest, request);
        request.setPrice(price);

        log.info("Sending payment request: {}", request);

        return webClient.post()
                .uri("http://localhost:8083/payment/process")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(OrderResponseDTO.class)
                .doOnNext(response -> log.info("Payment processed successfully: {}", response))
                .doOnError(e -> log.error("Error calling Payment Service: {}", e.getMessage(), e));
    }

    /**
     * Get product for payment with row-level lock
     */
    @Transactional
    public OrderResponseDTO getProductForPayment(OrderDTO paymentRequest) {
        log.info("getProductForPayment() - Locking product for payment: {}", paymentRequest.getProductId());

        Inventory product = repository.findByIdAndLock(paymentRequest.getProductId())
                .orElseThrow(() -> new ProductNotFoundException("Product not found or out of stock"));

        if (paymentRequest.getQuantity() > product.getStock()) {
            log.warn("Product out of stock: productId={}, requested={}, available={}",
                    product.getProductId(), paymentRequest.getQuantity(), product.getStock());
            throw new ProductNotFoundException("Out of stock");
        }

        product.setStock(product.getStock() - paymentRequest.getQuantity());
        OrderResponseDTO response = new OrderResponseDTO();
        BeanUtils.copyProperties(product, response);
        response.setCoupons(product.getCoupons().get(0).toString());

        return response;
    }

    /**
     * Listen to order queue and add item to cart if available
     */
    @Transactional
    @RabbitListener(queues = "${order.queue}")
    public void checkQueueAddCart(OrderRequestDTO request) {
        log.info("checkQueueAddCart() - Received request from queue: {}", request);

        Inventory product = repository.findById(request.getProductId())
                .orElseThrow(() -> new ProductNotFoundException("Product not found or out of stock"));

        if (product.getStock() < request.getQuantity()) {
            log.info("Product not available in required quantity: {}", request.getProductId());
            return;
        }

        Cart cart = new Cart();
        cart.setProductId(product.getProductId());
        cart.setProductName(product.getProductName());
        cart.setPrice(product.getPrice());
        cart.setQuantity(request.getQuantity());
        cartRepository.save(cart);

        log.info("Added product ID {} to cart. Forwarding to payment queue.", request.getProductId());
        rabbitTemplate.convertAndSend(paymentExchange, paymentRoutingKey, request);
    }
}
