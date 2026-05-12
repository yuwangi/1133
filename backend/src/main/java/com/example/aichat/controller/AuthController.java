package com.example.aichat.controller;

import com.example.aichat.model.User;
import com.example.aichat.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private com.example.aichat.util.JwtUtils jwtUtils;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "用户名已存在"));
        }
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "注册成功，请登录"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        Optional<User> existingUser = userRepository.findByUsername(user.getUsername());
        if (existingUser.isPresent() && existingUser.get().getPassword().equals(user.getPassword())) {
            User loggedInUser = existingUser.get();
            String token = jwtUtils.generateToken(loggedInUser.getUsername(), loggedInUser.getId());
            return ResponseEntity.ok(Map.of(
                "user", loggedInUser,
                "token", token
            ));
        }
        return ResponseEntity.status(401).body(Map.of("message", "用户名或密码错误"));
    }
}
