package com.enterprise.ecommerce.auth.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.enterprise.ecommerce.auth.entity.UserEntity;
import com.enterprise.ecommerce.auth.repo.UserRepository;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean register(String username, String password) {
        if (username == null || password == null) return false;
        if (userRepository.findByUsername(username).isPresent()) return false;
        String encoded = passwordEncoder.encode(password);
        UserEntity entity = new UserEntity(username, encoded);
        userRepository.save(entity);
        return true;
    }

    public boolean authenticate(String username, String password) {
        if (username == null || password == null) return false;
        return userRepository.findByUsername(username)
                .map(u -> passwordEncoder.matches(password, u.getPassword()))
                .orElse(false);
    }
}
