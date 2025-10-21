package com.example.orderservice.service.impl;

import com.example.orderservice.dto.CustomerOrder;
import com.example.orderservice.dto.OrderEvent;
import com.example.orderservice.dto.PaymentEvent;
import com.example.orderservice.entity.Order;
import com.example.orderservice.repository.OrderRepository;
import com.example.orderservice.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.logging.Logger;


@Service
public class OrderServiceImpl implements OrderService {

    public final OrderRepository orderRepository;
    @Autowired
    private KafkaTemplate<String, OrderEvent> kafkaTemplate;
    @Autowired
    private KafkaTemplate<String, PaymentEvent> paymentKafkaTemplate;
    private Logger logger = Logger.getLogger(OrderServiceImpl.class.getName());

    public OrderServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @KafkaListener(topics = "reversed-orders", groupId = "order-group")
    public void reverseOrder(String event) {
        logger.info("Reversing order with ID: " + event);
        try {
            OrderEvent orderEvent= new ObjectMapper().readValue(event, OrderEvent.class);

            Optional<Order> orderOptional = orderRepository.findById(orderEvent.getOrder().getOrderId());

            orderOptional.ifPresent(order -> {
                order.setStatus(Status.ORDER_FAILED.toString());
                orderRepository.save(order);
                logger.info("Order with ID: " + order.getId() + " has been reversed.");
            });
        }catch (Exception e){
            logger.severe("Failed to reverse order: " + e.getMessage());
        }
    }

    @KafkaListener(topics = "incoming-order", groupId = "user-group")
    public void processOrderEvent(String event) {
        logger.info("Processing order event: " + event);
        try {
            OrderEvent orderEvent = new ObjectMapper().readValue(event, OrderEvent.class);
            processOrder(orderEvent.getOrder());
        } catch (Exception e) {
            logger.severe("Failed to process order event: " + e.getMessage());
        }
    }
    @Override
    public void processOrder(CustomerOrder order) {
        Order newOrder = new Order();
        try {

            newOrder.setPrice(order.getAmount());
            newOrder.setItem(order.getItem());
            newOrder.setQuantity(order.getQuantity());
            newOrder.setStatus(Status.ORDER_CREATED.toString());
            newOrder.setCustomerId(order.getCustomerId());
            newOrder =orderRepository.save(newOrder);

            order.setOrderId(newOrder.getId());

            OrderEvent orderEvent = new OrderEvent();
            orderEvent.setType(Status.ORDER_CREATED.toString());
            orderEvent.setOrder(order);

            kafkaTemplate.send("new-orders", orderEvent);
        } catch (Exception e) {
            newOrder.setStatus(Status.ORDER_FAILED.toString());
            orderRepository.save(newOrder);
            logger.severe("Failed to process order: " + e.getMessage());
        }
    }

    @KafkaListener(topics = "outgoing-update", groupId = "payments-group")
    public void updateOrderStatus(String event) {
        logger.info("Updating order status for event: " + event);
        PaymentEvent orderEvent;

        try {
            orderEvent = new ObjectMapper().readValue(event, PaymentEvent.class);
            CustomerOrder order = orderEvent.getOrder();
            Optional<Order> orderOptional = orderRepository.findById(order.getOrderId());

            if (orderOptional.isPresent()) {
                Order existingOrder = orderOptional.get();
                existingOrder.setStatus(Status.ORDER_COMPLETED.toString());
                orderRepository.save(existingOrder);
                logger.info("Order with ID: " + existingOrder.getId() + " has been completed.");

                PaymentEvent orderEventToSend = new PaymentEvent();
                orderEventToSend.setType(Status.ORDER_COMPLETED.toString());
                orderEventToSend.setOrder(order);

                paymentKafkaTemplate.send("completed-orders", orderEventToSend);
            } else {
                logger.warning("Order with ID: " + order.getOrderId() + " not found.");
            }
        } catch (Exception e) {
            logger.severe("Failed to update order status: " + e.getMessage());
        }
    }

    public enum Status {
        ORDER_CREATED,
        ORDER_COMPLETED,
        ORDER_FAILED
    }

}


