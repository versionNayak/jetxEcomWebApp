
package com.example.cart.controller;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import com.example.cart.service.CartService;
import com.example.cart.model.CartItem;
@RestController
@RequestMapping("/api/cart")
public class CartController {
 private final CartService service;
 public CartController(CartService s){this.service=s;}
 @PostMapping("/{user}") public void add(@PathVariable String user,@RequestBody CartItem i){service.add(user,i);} 
 @GetMapping("/{user}") public List<Object> get(@PathVariable String user){return service.get(user);} }
