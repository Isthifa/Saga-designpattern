package com.example.orderservice.dto;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Payment {
    private String paymentId;
    private String orderId;
    private String status;
    private double amount;
}
