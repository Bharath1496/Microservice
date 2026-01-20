package com.dyashin.inventoryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderResponseDTO {

    private Long orderId;
    private int productId;
    private int quantity;
    private String coupons;
    private String productName;
    private String orderStatus;
    private String inventoryStatus;
    private String paymentStatus;
    private String notificationStatus;
    private String message;
    private double price;
    private double discountPrice;
}

