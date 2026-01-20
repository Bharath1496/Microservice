package com.dyashin.notificationservice.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderRequestDTO {
    private int productId;
    private String productName;
    private int quantity;
    private String email;
    private String couponCode;
    private double price;
   
}
