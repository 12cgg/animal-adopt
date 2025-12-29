package org.example.animaladopt.controller;

import org.example.animaladopt.mapper.AdoptionRequestMapper;
import org.example.animaladopt.mapper.UserMapper;
import org.example.animaladopt.pojo.AdoptionRequest;
import org.example.animaladopt.pojo.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private AdoptionRequestMapper adoptionRequestMapper;

    /**
     * 获取用户信息
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        try {
            User user = userMapper.findById(id);
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("message", "用户不存在"));
            }
            // 不返回密码
            user.setPassword(null);
            return ResponseEntity.ok(user);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "获取用户信息失败", "error", e.getMessage()));
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        try {
            User user = userMapper.findById(id);
            if (user == null) {
                return ResponseEntity.status(404).body(Map.of("message", "用户不存在"));
            }

            // 更新允许的字段
            if (updates.get("email") != null) {
                user.setEmail((String) updates.get("email"));
            }
            if (updates.get("phone") != null) {
                user.setPhone((String) updates.get("phone"));
            }
            if (updates.get("address") != null) {
                user.setAddress((String) updates.get("address"));
            }
            if (updates.get("occupation") != null) {
                user.setOccupation((String) updates.get("occupation"));
            }
            if (updates.get("experience") != null) {
                user.setExperience((String) updates.get("experience"));
            }

            int result = userMapper.update(user);
            if (result > 0) {
                user.setPassword(null);
                return ResponseEntity.ok(user);
            } else {
                return ResponseEntity.status(500).body(Map.of("message", "更新用户信息失败"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "更新用户信息失败", "error", e.getMessage()));
        }
    }

    /**
     * 获取用户的领养申请记录
     */
    @GetMapping("/{userId}/adoption-requests")
    public ResponseEntity<?> getUserAdoptionRequests(
            @PathVariable Long userId,
            @RequestParam(value = "status", required = false) String status) {
        try {
            List<AdoptionRequest> requests = adoptionRequestMapper.findByUserIdAndStatus(userId, status);
            return ResponseEntity.ok(requests);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "获取领养申请记录失败", "error", e.getMessage()));
        }
    }
}