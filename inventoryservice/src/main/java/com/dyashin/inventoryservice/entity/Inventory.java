package com.dyashin.inventoryservice.entity;

import java.util.List;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Inventory {
	
	@Id
	private Long productId;
	private String productName;
	private Double price;
	private Long stock;

	@ElementCollection
	private List<String> coupons;

}
