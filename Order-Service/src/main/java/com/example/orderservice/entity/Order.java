package com.example.orderservice.entity;

import com.example.orderservice.dto.AuditTable;
import jakarta.persistence.*;
import lombok.Data;

@Entity(name = "orders")
@Data
public class Order extends AuditTable implements java.io.Serializable {

    private static long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String item;

    private int quantity;

    private double price;

    private String status;

    @Column(name = "customer_id")
    private long customerId;

    public Order(String item, int quantity, double price, String status) {
        this.item = item;
        this.quantity = quantity;
        this.price = price;
        this.status = status;
    }

    public Order() {

    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getItem() {
        return item;
    }

    public void setItem(String item) {
        this.item = item;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
