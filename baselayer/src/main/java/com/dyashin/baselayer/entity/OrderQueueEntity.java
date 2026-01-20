package com.dyashin.baselayer.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "order_queue")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderQueueEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long productId;
    private String productName;
    private String email;
    private Integer quantity;
    private Double price;
    private String couponCode;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
