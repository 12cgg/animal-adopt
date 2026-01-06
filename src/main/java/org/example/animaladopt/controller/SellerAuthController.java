package org.example.animaladopt.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.animaladopt.mapper.AdoptionRequestMapper;
import org.example.animaladopt.mapper.ConversationMapper;
import org.example.animaladopt.mapper.EvaluationMapper;
import org.example.animaladopt.mapper.PetMapper;
import org.example.animaladopt.mapper.SellerMapper;
import org.example.animaladopt.pojo.Seller;
import org.example.animaladopt.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/auth/seller")
public class SellerAuthController {

    @Autowired(required = false)
    private SellerMapper sellerMapper;
    @Autowired(required = false)
    private TokenService tokenService;
    @Autowired(required = false)
    private PetMapper petMapper;
    @Autowired(required = false)
    private AdoptionRequestMapper adoptionRequestMapper;
    @Autowired(required = false)
    private ConversationMapper conversationMapper;
    @Autowired(required = false)
    private EvaluationMapper evaluationMapper;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String loginName = body.get("loginName");
        String password = body.get("password");
        
        if (loginName == null || password == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "loginName and password required"));
        }
        
        Seller seller = null;
        try {
            if (sellerMapper != null) {
                seller = sellerMapper.findByLoginName(loginName);
            }
        } catch (Exception e) {
            // ignore DB errors for dev fallback
        }
        
        // Check if seller exists and password matches
        if (seller == null || !password.equals(seller.getPassword())) {
            return ResponseEntity.status(401).body(Map.of("message", "Invalid credentials"));
        }
        
        // Remove password from response for security
        seller.setPassword(null);
        
        String token;
        if (tokenService != null) {
            token = tokenService.createTokenForSeller(seller);
        } else {
            // fallback to in-memory token when Redis not available
            token = UUID.randomUUID().toString();
        }
        
        return ResponseEntity.ok(Map.of("token", token, "seller", seller, "userType", "SELLER"));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        String loginName = body.get("loginName");
        String password = body.get("password");
        String contactInfo = body.get("contactInfo");
        String location = body.get("location");
        
        if (name == null || name.isBlank() || loginName == null || loginName.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("message", "name, loginName and password are required"));
        }
        
        try {
            if (sellerMapper == null) {
                // If mapper unavailable (dev), return service unavailable so frontend sees failure
                return ResponseEntity.status(503).body(Map.of("message", "Seller service unavailable in this environment"));
            }
            
            // check existing
            Seller existing = sellerMapper.findByLoginName(loginName);
            if (existing != null) {
                return ResponseEntity.status(409).body(Map.of("message", "商家用户名已存在"));
            }
            
            Seller seller = new Seller();
            seller.setName(name);
            seller.setLoginName(loginName);
            seller.setPassword(password); // NOTE: plaintext for dev; hash in production
            seller.setContactInfo(contactInfo);
            seller.setLocation(location);
            
            sellerMapper.insert(seller);
            seller.setPassword(null);
            
            return ResponseEntity.status(201).body(Map.of("message", "商家注册成功", "seller", seller));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("message", "商家注册失败", "error", e.getMessage()));
        }
    }

    // 获取卖家信息
    @GetMapping("/seller")
    public ResponseEntity<?> getSeller(@RequestHeader(value = "Authorization", required = false) String authorization,
                                   HttpServletRequest request) {
        // attempt to extract token from multiple sources
        String token = extractToken(authorization, request);
        if (token == null || token.isBlank()) {
            return ResponseEntity.status(401).body(Map.of("message", "缺少授权信息"));
        }

        try {
            Seller seller = null;
            if (tokenService != null) {
                seller = tokenService.getSellerByToken(token);
            }
            
            if (seller != null) {
                seller.setPassword(null); // 不返回密码
                return ResponseEntity.ok(seller);
            } else {
                return ResponseEntity.status(401).body(Map.of("message", "无效的商家token"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "获取商家信息失败", "error", e.getMessage()));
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
        
        return null;
    }
}