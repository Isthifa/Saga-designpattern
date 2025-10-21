package com.example.paymentservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderEvent {
    private String type;

    private CustomerOrder order;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public CustomerOrder getOrder() {
        return order;
    }

    public void setOrder(CustomerOrder order) {
        this.order = order;
    }

    //
//    private Status status;
//    private CustomerOrder order;
//    private String message;
//
//    public OrderEvent(Status status, CustomerOrder order, String message) {
//        this.status = status;
//        this.order = order;
//        this.message = message;
//    }
//
//    public Status getStatus() {
//        return status;
//    }
//
//    public void setStatus(Status status) {
//        this.status = status;
//    }
//
//    public CustomerOrder getOrder() {
//        return order;
//    }
//
//    public void setOrder(CustomerOrder order) {
//        this.order = order;
//    }
//
//    public String getMessage() {
//        return message;
//    }
//
//    public void setMessage(String message) {
//        this.message = message;
//    }
}
