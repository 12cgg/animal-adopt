package org.example.animaladopt.controller;

import org.example.animaladopt.mapper.PetMapper;
import org.example.animaladopt.pojo.AdoptionRequest;
import org.example.animaladopt.pojo.Pet;
import org.example.animaladopt.pojo.Seller;
import org.example.animaladopt.service.AdoptionRequestService;
import org.example.animaladopt.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/seller/adoption-requests")
public class SellerAdoptionRequestController {

    @Autowired
    private AdoptionRequestService adoptionRequestService;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private PetMapper petMapper;

    @GetMapping
    public ResponseEntity<?> getSellerAdoptionRequests(
            @RequestParam(value = "status", required = false) String status,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        // 验证卖家身份
        String token = extractToken(authorization);
        if (token == null || token.isBlank()) {
            return ResponseEntity.status(401).body(Map.of("message", "缺少授权信息"));
        }

        try {
            Seller seller = tokenService.getSellerByToken(token);
            if (seller == null) {
                return ResponseEntity.status(401).body(Map.of("message", "无效的卖家token"));
            }

            // 获取与该卖家相关的领养申请
            List<AdoptionRequest> requests = adoptionRequestService.findBySellerId(seller.getId());
            
            // 如果有状态筛选，则过滤结果
            if (status != null && !status.trim().isEmpty()) {
                requests = requests.stream()
                        .filter(req -> req.getStatus().name().equals(status))
                        .collect(Collectors.toList());
            }

            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "获取领养申请失败", "error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateRequestStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String reason,
            @RequestHeader(value = "Authorization", required = false) String authorization) {

        // 验证卖家身份
        String token = extractToken(authorization);
        if (token == null || token.isBlank()) {
            return ResponseEntity.status(401).body(Map.of("message", "缺少授权信息"));
        }

        try {
            Seller seller = tokenService.getSellerByToken(token);
            if (seller == null) {
                return ResponseEntity.status(401).body(Map.of("message", "无效的卖家token"));
            }

            // 验证该申请是否属于该卖家
            List<AdoptionRequest> sellerRequests = adoptionRequestService.findBySellerId(seller.getId());
            boolean isSellerRequest = sellerRequests.stream()
                    .anyMatch(req -> req.getId().equals(id));

            if (!isSellerRequest) {
                return ResponseEntity.status(403).body(Map.of("message", "无权访问此领养申请"));
            }

            // 获取申请信息以更新宠物状态
            AdoptionRequest request = adoptionRequestService.findById(id);
            if (request == null) {
                return ResponseEntity.status(404).body(Map.of("message", "领养申请不存在"));
            }

            // 更新状态
            AdoptionRequest updated = adoptionRequestService.updateStatus(id, status, reason);
            if (updated == null) {
                return ResponseEntity.status(404).body(Map.of("message", "领养申请不存在"));
            }

            // 如果是批准申请，更新宠物状态为已领养
            if ("APPROVED".equals(status)) {
                Pet pet = petMapper.findById(request.getPetId());
                if (pet != null) {
                    pet.setAdoptedStatus(1); // 设置为已领养状态
                    petMapper.update(pet);
                }
            }

            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "更新领养申请状态失败", "error", e.getMessage()));
        }
    }

    private String extractToken(String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }
        return null;
    }
}