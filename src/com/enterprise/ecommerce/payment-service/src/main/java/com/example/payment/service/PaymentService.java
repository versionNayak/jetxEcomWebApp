package com.example.payment.service;

import com.example.payment.entity.PaymentEntity;
import com.example.payment.event.OrderEvent;
import com.example.payment.repo.PaymentRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentProcessor paymentProcessor;
    private final ObjectMapper objectMapper;

    public PaymentService(PaymentRepository paymentRepository, PaymentProcessor paymentProcessor, ObjectMapper objectMapper) {
        this.paymentRepository = paymentRepository;
        this.paymentProcessor = paymentProcessor;
        this.objectMapper = objectMapper;
    }

    @org.springframework.kafka.annotation.KafkaListener(topics = "order-created")
    @Transactional
    public void onOrderCreated(String message) {
        try {
            OrderEvent event = objectMapper.readValue(message, OrderEvent.class);
            createAndProcess(event);
        } catch (JsonProcessingException ex) {
            // invalid message - log and ignore
            System.err.println("Failed to parse order-created message: " + ex.getMessage());
        }
    }

    @Transactional
    public PaymentEntity createAndProcess(OrderEvent event) {
        // idempotency: return existing if idempotencyKey found
        if (event.getIdempotencyKey() != null) {
            Optional<PaymentEntity> existing = paymentRepository.findByIdempotencyKey(event.getIdempotencyKey());
            if (existing.isPresent()) return existing.get();
        }

        PaymentEntity payment = new PaymentEntity();
        payment.setOrderId(event.getOrderId());
        payment.setUserId(event.getUserId());
        payment.setAmount(event.getAmount());
        payment.setIdempotencyKey(event.getIdempotencyKey() != null ? event.getIdempotencyKey() : java.util.UUID.randomUUID().toString());
        payment.setStatus("PENDING");
        payment.setAttempts(0);
        try {
            if (event.getMetadata() != null) {
                payment.setMetadata(objectMapper.writeValueAsString(event.getMetadata()));
            }
        } catch (JsonProcessingException e) {
            // ignore metadata if serialization fails
            payment.setMetadata(null);
        }

        try {
            payment = paymentRepository.save(payment);
        } catch (DataIntegrityViolationException ex) {
            // likely unique constraint on idempotencyKey - return existing
            return paymentRepository.findByIdempotencyKey(payment.getIdempotencyKey()).orElseThrow(() -> ex);
        }

        // delegate to processor which handles external provider, retries, circuit breaker and publishing
        paymentProcessor.processPayment(payment);
        return payment;
    }

    public Page<PaymentEntity> findAll(Pageable pageable) {
        return paymentRepository.findAll(pageable);
    }

    public Optional<PaymentEntity> findByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    public Optional<PaymentEntity> findById(Long id) {
        return paymentRepository.findById(id);
    }
}
