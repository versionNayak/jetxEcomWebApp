// Add admin controller to list and retry payments
package com.example.payment.controller;

import com.example.payment.entity.PaymentEntity;
import com.example.payment.service.PaymentProcessor;
import com.example.payment.service.PaymentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/payments")
public class PaymentAdminController {

    private final PaymentService paymentService;
    private final PaymentProcessor paymentProcessor;

    public PaymentAdminController(PaymentService paymentService, PaymentProcessor paymentProcessor) {
        this.paymentService = paymentService;
        this.paymentProcessor = paymentProcessor;
    }

    @GetMapping
    public ResponseEntity<?> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        Page<PaymentEntity> p = paymentService.findAll(PageRequest.of(page, size));
        return ResponseEntity.ok(p);
    }

    @PostMapping("/{id}/retry")
    public ResponseEntity<?> retry(@PathVariable Long id) {
        return paymentService.findById(id)
                .map(payment -> {
                    try {
                        paymentProcessor.processPayment(payment);
                        return ResponseEntity.ok(payment);
                    } catch (Exception ex) {
                        return ResponseEntity.status(500).body(ex.getMessage());
                    }
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}

