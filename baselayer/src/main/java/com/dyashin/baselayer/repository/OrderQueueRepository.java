package com.dyashin.baselayer.repository;

import com.dyashin.baselayer.entity.OrderQueueEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderQueueRepository extends JpaRepository<OrderQueueEntity, Long> {

}
