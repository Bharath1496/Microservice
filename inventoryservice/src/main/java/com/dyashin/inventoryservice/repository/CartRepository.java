package com.dyashin.inventoryservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dyashin.inventoryservice.entity.Cart;

public interface CartRepository extends JpaRepository<Cart, Long> {

}
