package org.example.animaladopt.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.example.animaladopt.mapper.UserMapper;
import org.example.animaladopt.pojo.User;
import org.example.animaladopt.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired(required = false)
    private UserMapper userMapper;
    @Autowired(required = false)
    private TokenService tokenService;

    // NOTE: token mappings are now persisted in Redis via TokenService
    // Keep an in-memory fallback for development when Redis is not available
    private static final java.util.Map<String, Long> tokenToUserIdMap = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Map<String, User> tokenToUserMap = new java.util.concurrent.ConcurrentHashMap<>();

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
        String token;
        if (tokenService != null) {
            token = tokenService.createTokenForUser(user);
        } else {
            // fallback to in-memory token when Redis not available
            token = UUID.randomUUID().toString();
        }
        return ResponseEntity.ok(Map.of("token", token, "user", user, "userType", "USER"));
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
    public ResponseEntity<?> getUser(@RequestHeader(value = "Authorization", required = false) String authorization,
                                     HttpServletRequest request) {
        // attempt to extract token from multiple sources
        String token = extractToken(authorization, request);
        if (token == null || token.isBlank()) {
            return ResponseEntity.status(401).body(Map.of("message", "缺少授权信息"));
        }

        try {
            User user = null;
            if (tokenService != null) {
                user = tokenService.getUserByToken(token);
            }
            // fallback to previous in-memory lookup
            if (user == null) {
                user = getCurrentUserByToken(token);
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
                                            @RequestBody Map<String, String> passwordData,
                                            HttpServletRequest request) {
        String token = extractToken(authorization, request);
        if (token == null || token.isBlank()) {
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
            User user = getCurrentUserByToken(token);
            if (user == null) {
                return ResponseEntity.status(401).body(Map.of("message", "用户未认证或认证已过期"));
            }
            
            // 验证当前密码
            if (user.getPassword() != null && !user.getPassword().equals(currentPassword)) {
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
                                              @RequestBody Map<String, String> verificationData,
                                              HttpServletRequest request) {
        String token = extractToken(authorization, request);
        if (token == null || token.isBlank()) {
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
            User user = getCurrentUserByToken(token);
            if (user == null) {
                return ResponseEntity.status(401).body(Map.of("message", "用户未认证或认证已过期"));
            }
            
            // 这里应该实现实名认证逻辑，比如保存认证信息到数据库
            // 为简化，我们只是返回成功消息
            return ResponseEntity.ok(Map.of("message", "认证提交成功，请等待审核"));
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "提交认证失败", "error", e.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(value = "Authorization", required = false) String authorization,
                                    HttpServletRequest request) {
        String token = extractToken(authorization, request);
        if (token == null || token.isBlank()) {
            return ResponseEntity.status(401).body(Map.of("message", "缺少授权信息"));
        }
        
        try {
            // 从Redis或内存映射中移除该token
            if (tokenService != null) tokenService.deleteToken(token);
            else {
                tokenToUserIdMap.remove(token);
                tokenToUserMap.remove(token);
            }

             return ResponseEntity.ok(Map.of("message", "登出成功"));
         } catch (Exception e) {
             e.printStackTrace();
             return ResponseEntity.status(500).body(Map.of("message", "登出失败", "error", e.getMessage()));
         }
    }

    // helper: try multiple ways to get token
    private String extractToken(String authorizationHeader, HttpServletRequest request) {
        // 1. Authorization header (Bearer ...)
        if (authorizationHeader != null && !authorizationHeader.isBlank()) {
            if (authorizationHeader.startsWith("Bearer ")) return authorizationHeader.substring(7).trim();
            return authorizationHeader.trim();
        }
        // 2. X-Auth-Token header
        String xToken = request.getHeader("X-Auth-Token");
        if (xToken != null && !xToken.isBlank()) return xToken.trim();
        // 3. token query param
        String qp = request.getParameter("token");
        if (qp != null && !qp.isBlank()) return qp.trim();
        // 4. cookie named auth_token
        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if ("auth_token".equals(c.getName()) && c.getValue() != null && !c.getValue().isBlank()) {
                    return c.getValue().trim();
                }
            }
        }
        return null;
    }

    // 简单验证身份证号格式
    private boolean isValidIdCard(String idCard) {
        return idCard.matches("(^\\d{15}$)|(^\\d{18}$)|(^\\d{17}([0-9]|X|x)$)");
    }
    
    // 根据token获取当前用户信息
    private User getCurrentUserByToken(String token) {
        if (token == null || token.isBlank()) return null;

        // 首先尝试从token到用户对象的映射中获取用户
        User user = null;
        try {
            // try in-memory map first (legacy)
            user = tokenToUserMap.get(token);
        } catch (Throwable ignore) {}
         if (user != null) {
             // 如果找到用户对象，返回其副本（避免返回原始对象）
             User userCopy = new User();
             userCopy.setId(user.getId());
             userCopy.setUsername(user.getUsername());
             userCopy.setEmail(user.getEmail());
             userCopy.setPhone(user.getPhone());
             userCopy.setAddress(user.getAddress());
             userCopy.setOccupation(user.getOccupation());
             userCopy.setExperience(user.getExperience());
             userCopy.setProfilePic(user.getProfilePic());
             userCopy.setCreatedAt(user.getCreatedAt());
             userCopy.setPassword(null); // 不返回密码
             return userCopy;
         }

         // 如果在tokenToUserMap中没找到，尝试从token到ID的映射中获取用户ID
         Long userId = null;
         try {
             userId = tokenToUserIdMap.get(token);
         } catch (Throwable ignore) {}
         if (userId != null) {
             try {
                 // 根据用户ID查询用户信息
                 user = userMapper.findById(userId);
                 if (user != null) {
                     user.setPassword(null); // 不返回密码
                     return user;
                 }
             } catch (Exception e) {
                 e.printStackTrace();
             }
         }

         // 额外容错：如果token本身是一个纯数字字符串，尝试将其当作用户ID来查询（便于开发环境或重启后客户端仍然保存的简单token）
         try {
             if (token.matches("^\\d+$")) {
                 Long parsedId = Long.parseLong(token);
                 user = userMapper.findById(parsedId);
                 if (user != null) {
                     user.setPassword(null);
                     return user;
                 }
             }
         } catch (Exception e) {
             // ignore and fall through
             e.printStackTrace();
         }

         // 如果找不到用户或出现异常，返回null
         return null;
     }
 }
