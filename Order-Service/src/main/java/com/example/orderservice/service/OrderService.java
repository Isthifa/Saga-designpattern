package com.example.orderservice.service;

import com.example.orderservice.dto.CustomerOrder;

public interface OrderService {
    void processOrder(CustomerOrder order);
}
