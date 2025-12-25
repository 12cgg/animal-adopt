package org.example.animaladopt.controller;

// ...existing code...
import org.example.animaladopt.mapper.UserMapper;
import org.example.animaladopt.pojo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired(required = false)
    private UserMapper userMapper;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "username and password required"));
        }
        User user = null;
        try {
            if (userMapper != null) {
                user = userMapper.findByUsername(username);
            }
        } catch (Exception e) {
            // ignore DB errors for dev fallback
        }
        // Dev fallback: if no user in DB, allow built-in admin account
        if (user == null) {
            if ("admin".equals(username) && "123456".equals(password)) {
                user = new User();
                user.setId(1L);
                user.setUsername("admin");
                user.setEmail("admin@example.com");
                user.setPassword(null);
            } else {
                return ResponseEntity.status(401).body(Map.of("message", "Invalid credentials"));
            }
        } else {
            // user found in DB: compare plaintext password (dev only)
            if (!password.equals(user.getPassword())) {
                return ResponseEntity.status(401).body(Map.of("message", "Invalid credentials"));
            }
            user.setPassword(null);
        }
        String token = UUID.randomUUID().toString();
        return ResponseEntity.ok(Map.of("token", token, "user", user));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String email = body.get("email");
        String password = body.get("password");
        if (username == null || username.isBlank() || password == null || password.isBlank() || email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "username, email and password are required"));
        }
        try {
            if (userMapper == null) {
                // If mapper unavailable (dev), return service unavailable so frontend sees failure
                return ResponseEntity.status(503).body(Map.of("message", "User service unavailable in this environment"));
            }
            // check existing
            User existing = userMapper.findByUsername(username);
            if (existing != null) {
                return ResponseEntity.status(409).body(Map.of("message", "用户名已存在"));
            }
            User user = new User();
            user.setUsername(username);
            user.setPassword(password); // NOTE: plaintext for dev; hash in production
            user.setEmail(email);
            // other fields optional
            userMapper.insert(user);
            user.setPassword(null);
            return ResponseEntity.status(201).body(Map.of("message", "注册成功", "user", user));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "注册失败", "error", e.getMessage()));
        }
    }

    @GetMapping("/user")
    public ResponseEntity<?> getUser(@RequestHeader(value = "Authorization", required = false) String authorization) {
        // minimal stub: in a real app you'd validate the token and return the user
        if (authorization == null || authorization.isBlank()) {
            return ResponseEntity.status(401).body(Map.of("message", "Missing Authorization"));
        }
        return ResponseEntity.ok(Map.of("message", "token accepted (no validation in dev stub)"));
    }
}
