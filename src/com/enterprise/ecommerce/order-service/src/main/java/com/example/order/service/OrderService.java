
package com.example.order.service;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import com.example.order.repo.OrderRepository;
import com.example.order.entity.Order;
@Service
public class OrderService {
 private final OrderRepository repo;
 private final KafkaTemplate<String,Order> kafka;
 public OrderService(OrderRepository r,KafkaTemplate<String,Order> k){this.repo=r;this.kafka=k;}
 public Order create(){
  Order o=new Order(); o.setStatus("CREATED");
  o=repo.save(o);
  kafka.send("order-created",o);
  return o;
 }
}
