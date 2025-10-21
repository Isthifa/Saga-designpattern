package com.example.paymentservice.controller;

import com.example.paymentservice.dto.CustomerOrder;
import com.example.paymentservice.dto.OrderEvent;
import com.example.paymentservice.dto.PaymentEvent;
import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.repository.PaymentRepository;
import com.example.paymentservice.service.impl.PaymentServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Optional;

@Controller
public class PaymentController {

    private final PaymentRepository paymentRepository;
    private final Logger logger = org.slf4j.LoggerFactory.getLogger(PaymentController.class);
    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    private final KafkaTemplate<String, OrderEvent> kafkaOrderTemplate;

    public PaymentController(PaymentRepository paymentRepository, KafkaTemplate<String, PaymentEvent> kafkaTemplate, KafkaTemplate<String, OrderEvent> kafkaOrderTemplate) {
        this.paymentRepository = paymentRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaOrderTemplate = kafkaOrderTemplate;
    }

    @KafkaListener(topics = "new-orders", groupId = "order-group")
    public void processPaymentListen(String event) {
        logger.info("Received event: " + event);

        OrderEvent orderEvent;
        try {
            orderEvent = new ObjectMapper().readValue(event, OrderEvent.class);
        } catch (Exception e) {
            logger.error("Invalid order event JSON: " + event, e);
            // Optionally send to Dead Letter Topic
            return; // stop retrying bad JSON
        }

        CustomerOrder order = orderEvent.getOrder();

        // Check if payment already exists (idempotency)
        List<Payment> existingPayment = paymentRepository.findByOrderId(order.getOrderId());
        if (!existingPayment.isEmpty()) {
            logger.warn("Payment already exists for order ID: " + order.getOrderId());
            return; // skip processing
        }

        Payment payment = new Payment();
        payment.setAmount(order.getAmount());
        payment.setMode(order.getPaymentMode());
        payment.setOrderId(order.getOrderId());
        payment.setStatus(PaymentServiceImpl.PaymentStatus.PAYMENT_SUCCESS.toString());

        try {
            paymentRepository.save(payment);

            PaymentEvent paymentEvent = new PaymentEvent();
            paymentEvent.setType("PAYMENT_COMPLETED");
            paymentEvent.setOrder(order);

            kafkaTemplate.send("outgoing-update", paymentEvent);

            logger.info("Payment processed and event sent for order ID: " + order.getOrderId());
        } catch (Exception e) {
            logger.error("Failed to save payment or send event for order ID: " + order.getOrderId(), e);

            // Optional: Send to Dead Letter Topic instead of retry loop
            // kafkaOrderTemplate.send("payment-failed-dlt", orderEvent);
        }
    }

}
