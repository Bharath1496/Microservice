package com.dyashin.baselayer.queue;

import com.dyashin.baselayer.dto.OrderRequestDTO;
import com.dyashin.baselayer.entity.OrderQueueEntity;
import com.dyashin.baselayer.repository.OrderQueueRepository;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
@RequiredArgsConstructor
public class OrderQueue {

    private final OrderQueueRepository repository;

    // Add order to queue
    public  String enqueue(OrderRequestDTO dto) {
        OrderQueueEntity entity = OrderQueueEntity.builder()
                .productId((long)dto.getProductId())
                .productName(dto.getProductName())
                .email(dto.getEmail())
                .quantity(dto.getQuantity())
                .price(dto.getPrice())
                .couponCode(dto.getCouponCode())
                .build();
        OrderQueueEntity entry= repository.save(entity);
        if(entry==null) {
        	return "unsucessfull";
        }
        return "success";
    }

    // Remove and return the oldest order
    public  OrderRequestDTO dequeue() {
    	Optional<OrderQueueEntity> value= repository.findAll().stream()
                .sorted((a, b) -> a.getId().compareTo(b.getId()))
                .findFirst()
                .map(order -> {
                    repository.delete(order);
                    return order;
                });
    	OrderRequestDTO dto=new OrderRequestDTO();
    	BeanUtils.copyProperties(value, dto);
    	return dto;
    	
    }
}
