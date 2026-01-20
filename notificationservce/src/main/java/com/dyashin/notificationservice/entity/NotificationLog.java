package com.dyashin.notificationservice.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * JPA Entity for logging notification messages.
 * Uses Lombok for boilerplate code generation (getters, setters, constructors, builder).
 */
@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // NOTE: Changed 'orde_id' to 'orderId' and corrected case for readability
    private Long orderId;

    // IMPORTANT FIX: 'from' is a reserved keyword in MySQL.
    // We use @Column to force Hibernate to quote the column name (e.g., `from`).
    @Column(name = "`from`")
    private String from;

    // IMPORTANT FIX: 'to' is also a reserved keyword in some SQL dialects.
    @Column(name = "`to`")
    private String to;

    private String message;
    private String messageType;
    private String notificationStatus;
    private String paymentStatus;
    private Integer productId;
    private String productName;
    private Double price;
    private LocalDateTime time;

    public void setOrdeId(Long orderId) {
        this.orderId = orderId;
    }
}
