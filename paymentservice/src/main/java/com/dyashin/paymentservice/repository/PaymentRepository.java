package com.dyashin.paymentservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dyashin.paymentservice.entity.Transaction;

public interface PaymentRepository extends JpaRepository<Transaction, Integer>{

}
