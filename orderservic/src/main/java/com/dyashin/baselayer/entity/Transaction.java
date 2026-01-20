package com.dyashin.baselayer.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class Transaction {

	@Id
	private Long orderId;
	private Integer productId;
	private String productName;
	private String email;
	private Integer quantity;
	private Double price;
	private Double discountPrice;
	private LocalDateTime time;
}
