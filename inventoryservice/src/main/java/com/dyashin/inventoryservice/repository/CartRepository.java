package com.dyashin.inventoryservice.repository;

import com.dyashin.inventoryservice.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart,Long> {
}
