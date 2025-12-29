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
        if (authorization == null || authorization.isBlank()) {
            return ResponseEntity.status(401).body(Map.of("message", "缺少授权信息"));
        }
        
        try {
            // 从authorization header中提取token（格式为 "Bearer <token>"）
            String token = null;
            if (authorization.startsWith("Bearer ")) {
                token = authorization.substring(7);
            } else {
                token = authorization;
            }
            
            // 在实际应用中，这里应该验证JWT token并从中提取用户ID
            // 但现在我们使用一个简单的逻辑，基于token查找已登录的用户
            // 为了简化，我们假设token是用户ID
            
            // 检查token是否存在于session或缓存中（这里简化处理）
            // 实际应用中需要一个token管理机制
            User user = null;
            
            // 这里使用一个简化的逻辑来模拟用户验证
            // 实际上，应该有一个token到用户ID的映射
            // 为了演示，我们使用一个固定的逻辑
            if (token != null && !token.isEmpty()) {
                // 模拟从token中获取用户ID的逻辑
                // 在实际应用中，这里应该解码JWT token并获取用户ID
                user = userMapper.findByUsername("admin"); // 简化处理
            }
            
            if (user != null) {
                user.setPassword(null); // 不返回密码
                return ResponseEntity.ok(user);
            } else {
                return ResponseEntity.status(401).body(Map.of("message", "无效的用户token"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "获取用户信息失败", "error", e.getMessage()));
        }
    }
    
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@RequestHeader(value = "Authorization", required = false) String authorization,
                                          @RequestBody Map<String, String> passwordData) {
        if (authorization == null || authorization.isBlank()) {
            return ResponseEntity.status(401).body(Map.of("message", "缺少授权信息"));
        }
        
        String currentPassword = passwordData.get("currentPassword");
        String newPassword = passwordData.get("newPassword");
        String confirmPassword = passwordData.get("confirmPassword");
        
        if (currentPassword == null || newPassword == null || confirmPassword == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "当前密码、新密码和确认密码都必须提供"));
        }
        
        if (!newPassword.equals(confirmPassword)) {
            return ResponseEntity.badRequest().body(Map.of("message", "新密码和确认密码不匹配"));
        }
        
        if (newPassword.length() < 6) {
            return ResponseEntity.badRequest().body(Map.of("message", "新密码长度不能少于6位"));
        }
        
        try {
            // 从authorization header中提取token
            String token = null;
            if (authorization.startsWith("Bearer ")) {
                token = authorization.substring(7);
            } else {
                token = authorization;
            }
            
            // 获取当前用户（简化处理）
            User user = userMapper.findByUsername("admin");
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("message", "用户不存在"));
            }
            
            // 验证当前密码
            if (!user.getPassword().equals(currentPassword)) {
                return ResponseEntity.status(400).body(Map.of("message", "当前密码错误"));
            }
            
            // 更新密码
            user.setPassword(newPassword);
            int result = userMapper.update(user);
            if (result > 0) {
                return ResponseEntity.ok(Map.of("message", "密码修改成功"));
            } else {
                return ResponseEntity.status(500).body(Map.of("message", "密码修改失败"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "密码修改失败", "error", e.getMessage()));
        }
    }
    
    @PostMapping("/user-verification")
    public ResponseEntity<?> submitVerification(@RequestHeader(value = "Authorization", required = false) String authorization,
                                          @RequestBody Map<String, String> verificationData) {
        if (authorization == null || authorization.isBlank()) {
            return ResponseEntity.status(401).body(Map.of("message", "缺少授权信息"));
        }
        
        String realName = verificationData.get("realName");
        String idCard = verificationData.get("idCard");
        
        if (realName == null || realName.trim().isEmpty() || idCard == null || idCard.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "真实姓名和身份证号都必须提供"));
        }
        
        // 简单验证身份证号格式
        if (!isValidIdCard(idCard)) {
            return ResponseEntity.badRequest().body(Map.of("message", "身份证号格式不正确"));
        }
        
        try {
            // 从authorization header中提取token
            String token = null;
            if (authorization.startsWith("Bearer ")) {
                token = authorization.substring(7);
            } else {
                token = authorization;
            }
            
            // 获取当前用户（简化处理）
            User user = userMapper.findByUsername("admin");
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("message", "用户不存在"));
            }
            
            // 这里应该实现实名认证逻辑，比如保存认证信息到数据库
            // 为简化，我们只是返回成功消息
            return ResponseEntity.ok(Map.of("message", "认证提交成功，请等待审核"));
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "提交认证失败", "error", e.getMessage()));
        }
    }
    
    // 简单验证身份证号格式
    private boolean isValidIdCard(String idCard) {
        return idCard.matches("(^\\d{15}$)|(^\\d{18}$)|(^\\d{17}([0-9]|X|x)$)");
    }
}
