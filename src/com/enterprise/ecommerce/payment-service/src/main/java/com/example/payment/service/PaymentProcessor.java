// Implement PaymentProcessor: selects provider, calls charge, handles 3DS flows and publishes results
package com.example.payment.service;

import com.example.payment.entity.PaymentEntity;
import com.example.payment.event.PaymentResultEvent;
import com.example.payment.provider.PaymentProvider;
import com.example.payment.provider.ProviderRegistry;
import com.example.payment.repo.PaymentRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
public class PaymentProcessor {

    private final ProviderRegistry registry;
    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper objectMapper;

    public PaymentProcessor(ProviderRegistry registry, PaymentRepository paymentRepository, KafkaTemplate<String, String> kafka, ObjectMapper objectMapper) {
        this.registry = registry;
        this.paymentRepository = paymentRepository;
        this.kafka = kafka;
        this.objectMapper = objectMapper;
    }

    @CircuitBreaker(name = "paymentCB", fallbackMethod = "processFallback")
    @Retry(name = "paymentRetry")
    @Transactional
    public void processPayment(PaymentEntity payment) {
        // select provider from metadata if provided
        Map<String, String> metadataMap = parseMetadata(payment.getMetadata());
        String providerName = metadataMap.getOrDefault("provider", "mock");
        PaymentProvider provider = registry.get(providerName);

        try {
            PaymentProvider.Response resp = provider.charge(payment.getAmount(), payment.getOrderId(), payment.getIdempotencyKey(), metadataMap);

            payment.setProviderResponse(resp.getMessage());
            if (resp.isSuccess()) {
                payment.setStatus("SUCCESS");
                paymentRepository.save(payment);
                publishSuccess(payment);
            } else {
                // provider may return a 3DS session in resp.data
                Map<String,String> data = resp.getData() != null ? resp.getData() : new HashMap<>();
                if (data.containsKey("3ds_redirect")) {
                    payment.setStatus("PENDING_3DS");
                    payment.setProviderResponse(data.get("3ds_redirect"));
                    paymentRepository.save(payment);
                    // the front-end should redirect the user to the redirect URL returned by the provider
                    // provider is responsible for calling the 3DS callback endpoint when complete
                } else {
                    payment.setStatus("FAILED");
                    paymentRepository.save(payment);
                    publishFailure(payment);
                    throw new RuntimeException("Provider declined: " + resp.getMessage());
                }
            }
        } catch (Exception ex) {
            // Let circuit breaker / retry handle; rethrow to trigger fallback
            throw new RuntimeException(ex);
        }
    }

    // called by callback controller when 3DS flow completes
    @Transactional
    public void finalize3DS(String idempotencyKey, PaymentProvider.ThreeDSResult result) {
        Optional<PaymentEntity> opt = paymentRepository.findByIdempotencyKey(idempotencyKey);
        if (opt.isEmpty()) throw new IllegalArgumentException("Unknown payment with idempotencyKey=" + idempotencyKey);
        PaymentEntity payment = opt.get();
        if (result.isSuccess()) {
            payment.setStatus("SUCCESS");
            payment.setProviderResponse(result.getMessage());
            paymentRepository.save(payment);
            publishSuccess(payment);
        } else {
            payment.setStatus("FAILED");
            payment.setProviderResponse(result.getMessage());
            paymentRepository.save(payment);
            publishFailure(payment);
        }
    }

    // fallback for circuit breaker / retry
    public void processFallback(PaymentEntity payment, Throwable t) {
        payment.setAttempts(payment.getAttempts() + 1);
        payment.setStatus("FAILED");
        payment.setProviderResponse(t == null ? "fallback" : t.getMessage());
        paymentRepository.save(payment);
        publishFailure(payment);
    }

    private void publishSuccess(PaymentEntity payment) {
        PaymentResultEvent e = new PaymentResultEvent();
        e.setOrderId(payment.getOrderId());
        e.setPaymentId(payment.getId());
        e.setStatus("SUCCESS");
        e.setProviderResponse(payment.getProviderResponse());
        try {
            String payload = objectMapper.writeValueAsString(e);
            kafka.send("payment-success", payload);
        } catch (JsonProcessingException ex) {
            kafka.send("payment-success", "{\"orderId\":" + e.getOrderId() + "}");
        }
    }

    private void publishFailure(PaymentEntity payment) {
        PaymentResultEvent e = new PaymentResultEvent();
        e.setOrderId(payment.getOrderId());
        e.setPaymentId(payment.getId());
        e.setStatus("FAILED");
        e.setProviderResponse(payment.getProviderResponse());
        try {
            String payload = objectMapper.writeValueAsString(e);
            kafka.send("payment-failed", payload);
        } catch (JsonProcessingException ex) {
            kafka.send("payment-failed", "{\"orderId\":" + e.getOrderId() + "}");
        }
    }

    private Map<String,String> parseMetadata(String json) {
        if (json == null || json.isBlank()) return new HashMap<>();
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (Exception ex) {
            return new HashMap<>();
        }
    }
}

