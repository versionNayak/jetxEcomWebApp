
package com.example.order.entity;
import jakarta.persistence.*;
@Entity
@Table(name="orders")
public class Order {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
 private Long id;
 private String status;
 public Long getId(){return id;} public void setId(Long id){this.id=id;}
 public String getStatus(){return status;} public void setStatus(String s){this.status=s;}
}
