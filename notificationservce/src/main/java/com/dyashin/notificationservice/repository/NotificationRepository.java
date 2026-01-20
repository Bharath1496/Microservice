package com.dyashin.notificationservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.dyashin.notificationservice.entity.NotificationLogs;

@Repository
public interface NotificationRepository extends JpaRepository<NotificationLogs, Long>{

}
