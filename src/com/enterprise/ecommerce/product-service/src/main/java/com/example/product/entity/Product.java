
package com.example.product.entity;
import jakarta.persistence.*;
@Entity
public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
 private Long id;
 private String name;
 private double price;
 private int stock;
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getName(){return name;} public void setName(String n){this.name=n;}
 public double getPrice(){return price;} public void setPrice(double p){this.price=p;}
 public int getStock(){return stock;} public void setStock(int s){this.stock=s;}
}
