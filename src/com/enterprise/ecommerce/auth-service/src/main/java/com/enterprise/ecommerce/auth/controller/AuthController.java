package com.enterprise.ecommerce.auth.controller;

import com.enterprise.ecommerce.common.dto.UserDTO;
import com.enterprise.ecommerce.auth.service.UserService;
import com.enterprise.ecommerce.auth.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody UserDTO user) {
        boolean ok = userService.register(user.getUsername(), user.getPassword());
        if (!ok) return ResponseEntity.badRequest().body("user exists");
        return ResponseEntity.ok("registered");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody UserDTO user) {
        boolean auth = userService.authenticate(user.getUsername(), user.getPassword());
        if (!auth) return ResponseEntity.status(401).body("invalid credentials");
        String token = jwtUtil.generateToken(user.getUsername());
        return ResponseEntity.ok().body(java.util.Map.of("token", token));
    }
}

