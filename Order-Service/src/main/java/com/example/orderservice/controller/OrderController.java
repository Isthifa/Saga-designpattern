package com.example.orderservice.controller;


import com.example.orderservice.dto.CustomerOrder;
import com.example.orderservice.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/process")
    public ResponseEntity<String> sendOrder(@RequestBody CustomerOrder order) {
        try {
            orderService.processOrder(order);
        }
        catch (Exception e){
            return ResponseEntity.internalServerError().body("Failed to process order: " + e.getMessage());
        }
        return ResponseEntity.ok("Order is being processed");
    }

}
