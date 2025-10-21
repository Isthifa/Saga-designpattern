package com.example.paymentservice.service.impl;

import com.example.paymentservice.dto.CustomerOrder;
import com.example.paymentservice.dto.OrderEvent;
import com.example.paymentservice.dto.PaymentEvent;
import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.repository.PaymentRepository;
import com.example.paymentservice.service.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final Logger logger = org.slf4j.LoggerFactory.getLogger(PaymentServiceImpl.class);
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public PaymentServiceImpl(PaymentRepository paymentRepository, KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.paymentRepository = paymentRepository;
        this.kafkaTemplate = kafkaTemplate;
    }


    @Override
    @KafkaListener(topics = "reversed-payments", groupId = "payments-group")
    public void revsersPayment(String event) {
        logger.info("Received event to reverse payment: " + event);
        try {
            PaymentEvent paymentEvent = new ObjectMapper().readValue(event, PaymentEvent.class);

            CustomerOrder order = paymentEvent.getOrder();

            Iterable<Payment> payments= paymentRepository.findByOrderId(order.getOrderId());

            payments.forEach(payment -> {
                payment.setStatus(PaymentStatus.PAYMENT_FAILED.toString());
                paymentRepository.save(payment);
                logger.info("Payment with ID: " + payment.getPaymentId() + " has been reversed.");
            });

            OrderEvent orderEvent = new OrderEvent();
            orderEvent.setOrder(paymentEvent.getOrder());
            orderEvent.setType("ORDER_REVERSED");
            kafkaTemplate.send("reversed-orders", orderEvent);

        } catch (Exception e) {
            logger.error("Failed to reverse payment: " + e.getMessage());
        }

    }

    public enum PaymentStatus{
        PAYMENT_SUCCESS,
        PAYMENT_FAILED,
        PAYMENT_CREATED
    }
}
