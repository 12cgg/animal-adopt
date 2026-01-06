package org.example.animaladopt.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.example.animaladopt.mapper.AdoptionRequestMapper;
import org.example.animaladopt.mapper.ConversationMapper;
import org.example.animaladopt.mapper.EvaluationMapper;
import org.example.animaladopt.mapper.PetMapper;
import org.example.animaladopt.pojo.Seller;
import org.example.animaladopt.pojo.AdoptionRequest;
import org.example.animaladopt.pojo.Conversation;
import org.example.animaladopt.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seller")
@CrossOrigin(origins = "*")
public class SellerDataController {

    @Autowired
    private TokenService tokenService;

    @Autowired
    private PetMapper petMapper;

    @Autowired
    private AdoptionRequestMapper adoptionRequestMapper;

    @Autowired
    private ConversationMapper conversationMapper;

    @Autowired
    private EvaluationMapper evaluationMapper;

    // 获取卖家中心仪表板数据
    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboardData(HttpServletRequest request) {
        String token = extractToken(request.getHeader("Authorization"), request);
        if (token == null || token.isBlank()) {
            return ResponseEntity.status(401).body(Map.of("message", "缺少授权信息"));
        }

        try {
            Seller seller = null;
            if (tokenService != null) {
                seller = tokenService.getSellerByToken(token);
            }
            
            if (seller == null) {
                return ResponseEntity.status(401).body(Map.of("message", "无效的商家token"));
            }
            
            Long sellerId = seller.getId();
            
            // 获取宠物数量
            int petCount = petMapper.countBySellerId(sellerId);
            
            // 获取待处理申请数量
            int pendingApplications = adoptionRequestMapper.countBySellerIdAndStatus(sellerId, "PENDING");
            
            // 获取未读消息数量
            int unreadMessages = conversationMapper.countUnreadBySellerId(sellerId);
            
            // 获取平均评分
            Double averageRating = evaluationMapper.getAverageRatingBySellerId(sellerId);
            if (averageRating == null) averageRating = 0.0;
            
            // 获取最近的领养申请（Mapper 返回 List<AdoptionRequest>）
            List<AdoptionRequest> recentApplications = adoptionRequestMapper.getRecentBySellerId(sellerId, 5);

            // 获取最近的消息（Mapper 返回 List<Conversation>）
            List<Conversation> recentMessages = conversationMapper.getRecentBySellerId(sellerId, 5);

            Map<String, Object> dashboardData = new HashMap<>();
            dashboardData.put("petCount", petCount);
            dashboardData.put("pendingApplications", pendingApplications);
            dashboardData.put("unreadMessages", unreadMessages);
            dashboardData.put("averageRating", averageRating);
            dashboardData.put("recentApplications", recentApplications);
            dashboardData.put("recentMessages", recentMessages);
            
            return ResponseEntity.ok(dashboardData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "获取仪表板数据失败", "error", e.getMessage()));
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