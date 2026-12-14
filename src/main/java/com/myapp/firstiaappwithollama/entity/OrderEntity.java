package com.myapp.firstiaappwithollama.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "orders")
@Data
public class OrderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", unique = true, nullable = false)
    private String orderId;

    private String customerName;

    private String productName;

    private String status;

    private String currentLocation;

    private LocalDate expectedDelivery;

    private BigDecimal totalAmount;

    private String paymentStatus;
}
