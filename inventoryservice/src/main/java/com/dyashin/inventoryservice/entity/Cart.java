package com.dyashin.inventoryservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity(name = "cart")
public class Cart {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long productId;

	@Column(name = "product_name", nullable = false, unique = true)
	private String productName;

	private Integer quantity;

	private Double price;
}
