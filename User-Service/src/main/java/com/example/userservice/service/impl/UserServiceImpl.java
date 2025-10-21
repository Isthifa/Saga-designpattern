package com.example.userservice.service.impl;

import com.example.userservice.dto.CustomerOrder;
import com.example.userservice.dto.OrderEvent;
import com.example.userservice.dto.PaymentEvent;
import com.example.userservice.entity.UserDb;
import com.example.userservice.repository.UserDbRepository;
import com.example.userservice.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;


@Service
public class UserServiceImpl implements UserService {

    private final UserDbRepository userDbRepository;

    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public UserServiceImpl(UserDbRepository userDbRepository, KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.userDbRepository = userDbRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public String getUserInfo(String userId) {
        return null;
    }

    @Override
    public String AddUser(UserDb userDb) {
        try {
            userDbRepository.save(userDb);
            return "User added successfully";
        } catch (Exception e) {
            return "Error adding user: " + e.getMessage();
        }
    }

    @Override
    public UserDb getUserById(String userId) {
        return null;
    }

    @Override
    public UserDb updateUser(String userId, UserDb userDb) {
        return null;
    }

    @Override
    public void deleteUser(String userId) {

    }

    @Override
    public Iterable<UserDb> getAllUsers() {
        return null;
    }

    @Override
    public boolean validateUser(String userId, String password) {
        return false;
    }

    @Override
    public UserDb getUserByEmail(String email) {
        return null;
    }

    @Override
    public String updateUserBalance(String email, Double newBalance) {
        try {
            if (!userDbRepository.existsByEmail(email)) {
                return "User not found";
            }
            if(newBalance < 0) {
                return "Balance cannot be negative";
            }
            userDbRepository.findByEmailAndUpdateBalance(email, newBalance);
            return "User balance updated successfully";
        }
        catch (Exception e) {
            return "Error updating user balance: " + e.getMessage();
        }
    }

    @Override
    public String getUserBalance(String email) {
        try {
            UserDb user = userDbRepository.findByEmail(email);
            if (user == null) {
                return "User not found";
            }
            return "User balance: " + user.getBalance();
        } catch (Exception e) {
            return "Error retrieving user balance: " + e.getMessage();
        }
    }

    @Override
    public String publishOrderEvent(CustomerOrder order) {
        try {
            // Create an OrderEvent
            OrderEvent orderEvent = new OrderEvent();
            orderEvent.setType("ORDER_CREATED");
            orderEvent.setOrder(order);

            // Publish the event to Kafka
            kafkaTemplate.send("incoming-order", orderEvent);

            return "Order event published successfully";
        } catch (Exception e) {
            return "Error publishing order event: " + e.getMessage();
        }
    }

    @KafkaListener(topics = "completed-orders", groupId = "order-group")
    public void completeOrder(String event) {
        try {
            PaymentEvent paymentEvent= new ObjectMapper().readValue(event, PaymentEvent.class);

            if(paymentEvent.getType().equals("ORDER_COMPLETED")) {
                CustomerOrder order = paymentEvent.getOrder();
                Optional<UserDb> user = userDbRepository.findById(order.getCustomerId());
                if (user.isPresent()) {
                    Double currentBalance = user.get().getBalance();
                    if (currentBalance >= order.getAmount()) {
                        userDbRepository.findByEmailAndUpdateBalance(user.get().getEmail(), currentBalance - order.getAmount());
                    }
                    else {
                        OrderEvent orderEvent = new OrderEvent();
                        orderEvent.setType("ORDER_REVERSED");
                        orderEvent.setOrder(order);
                        kafkaTemplate.send("reversed-orders", orderEvent);
                    }
                }
            }
        } catch (Exception e) {
            // Log the error
            System.err.println("Failed to process completed order: " + e.getMessage());
        }
    }


}
