package com.example.payment.controller;

import com.example.payment.entity.PaymentEntity;
import com.example.payment.event.OrderEvent;
import com.example.payment.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> getByOrder(@PathVariable Long orderId) {
        Optional<PaymentEntity> p = paymentService.findByOrderId(orderId);
        return p.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Optional<PaymentEntity> p = paymentService.findById(id);
        return p.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/process")
    public ResponseEntity<?> process(@RequestBody OrderEvent event) {
        PaymentEntity payment = paymentService.createAndProcess(event);
        return ResponseEntity.ok(payment);
    }
}
