
package com.example.product.controller;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import com.example.product.service.ProductService;
import com.example.product.entity.Product;
@RestController
@RequestMapping("/api/products")
public class ProductController {
 private final ProductService service;
 public ProductController(ProductService s){this.service=s;}
 @GetMapping
 public List<Product> all(){return service.all();}
 @PostMapping
 public Product save(@RequestBody Product p){return service.save(p);} 
}
