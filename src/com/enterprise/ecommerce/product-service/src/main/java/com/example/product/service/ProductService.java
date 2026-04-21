
package com.example.product.service;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;
import java.util.*;
import com.example.product.repo.ProductRepository;
import com.example.product.entity.Product;
@Service
public class ProductService {
 private final ProductRepository repo;
 public ProductService(ProductRepository r){this.repo=r;}
 @Cacheable("products")
 public List<Product> all(){return repo.findAll();}
 public Product save(Product p){return repo.save(p);} 
}
