package com.chaithu.stockservice.entity;

import com.chaithu.basedomains.dto.OrderStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderRecord {

    @Id
    private String orderId;
    private String productId;
    private String productName;
    private int quantity;
    private double price;
    private String customerEmail;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;
}
