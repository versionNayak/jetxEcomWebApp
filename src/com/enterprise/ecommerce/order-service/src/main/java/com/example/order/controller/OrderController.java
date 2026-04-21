
package com.example.order.controller;
import org.springframework.web.bind.annotation.*;
import com.example.order.service.OrderService;
import com.example.order.entity.Order;
@RestController
@RequestMapping("/api/orders")
public class OrderController {
 private final OrderService service;
 public OrderController(OrderService s){this.service=s;}
 @PostMapping public Order create(){return service.create();}
}
