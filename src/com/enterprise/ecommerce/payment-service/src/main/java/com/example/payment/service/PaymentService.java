
package com.example.payment.service;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import com.example.payment.event.OrderEvent;
@Service
public class PaymentService {
 private final KafkaTemplate<String,Object> kafka;
 public PaymentService(KafkaTemplate<String,Object> k){this.kafka=k;}
 @KafkaListener(topics="order-created")
 @CircuitBreaker(name="paymentCB", fallbackMethod="fallback")
 public void pay(OrderEvent event){
  if(Math.random()<0.3) throw new RuntimeException("Payment failed");
  kafka.send("payment-success",event);
 }
 public void fallback(OrderEvent e,Exception ex){kafka.send("payment-failed",e);} }
