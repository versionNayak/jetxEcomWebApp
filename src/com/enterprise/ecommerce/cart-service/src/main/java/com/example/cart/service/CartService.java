
package com.example.cart.service;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import java.util.List;
import com.example.cart.model.CartItem;
@Service
public class CartService {
 private final RedisTemplate<String,Object> redis;
 public CartService(RedisTemplate<String,Object> r){this.redis=r;}
 public void add(String user, CartItem item){redis.opsForList().rightPush("cart:"+user,item);} 
 public List<Object> get(String user){return redis.opsForList().range("cart:"+user,0,-1);} }
