package com.dyashin.orderservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dyashin.orderservice.entity.Cart;

public interface CartRepository extends JpaRepository<Cart, Long>{

}
