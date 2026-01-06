package org.example.animaladopt.controller;

import org.example.animaladopt.mapper.EvaluationMapper;
import org.example.animaladopt.mapper.PetMapper;
import org.example.animaladopt.mapper.UserMapper;
import org.example.animaladopt.pojo.Evaluation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class EvaluationController { // 保留此控制器，但使用不同路径避免冲突

    @Autowired
    private EvaluationMapper evaluationMapper;

    @Autowired
    private PetMapper petMapper;

    @Autowired
    private UserMapper userAccountMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 获取所有评价
     */
    @GetMapping("/evaluations/all")
    public ResponseEntity<?> getAllEvaluations() {
        try {
            String sql = "SELECT e.*, " +
                    "p.name as pet_name, p.seller_id, " +
                    "ua.username as user_name, ua.profile_pic as user_avatar " +
                    "FROM evaluation e " +
                    "JOIN pet p ON e.pet_id = p.id " +
                    "LEFT JOIN user_account ua ON e.user_id = ua.id " +
                    "ORDER BY e.date_submitted DESC";

            List<Map<String, Object>> evaluations = jdbcTemplate.queryForList(sql);

            return ResponseEntity.ok(evaluations);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "获取评价列表失败", "error", e.getMessage()));
        }
    }

    /**
     * 获取特定评价的回复
     */
    @GetMapping("/evaluations/{evaluationId}/replies/seller")
    public ResponseEntity<?> getReplies(@PathVariable Long evaluationId) {
        try {
            String sql = "SELECT er.*, ua.username as user_name " +
                    "FROM evaluation_reply er " +
                    "LEFT JOIN user_account ua ON er.user_id = ua.id " +
                    "WHERE er.evaluation_id = ? " +
                    "ORDER BY er.date_submitted ASC";

            List<Map<String, Object>> replies = jdbcTemplate.queryForList(sql, evaluationId);

            return ResponseEntity.ok(replies);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "获取回复失败", "error", e.getMessage()));
        }
    }

    /**
     * 为评价添加回复
     */
    @PostMapping("/evaluations/{evaluationId}/replies/seller")
    public ResponseEntity<?> postReply(@PathVariable Long evaluationId, @RequestBody Map<String, Object> body) {
        try {
            String content = (String) body.get("content");
            Object userIdObj = body.get("userId");
            Boolean isSeller = (Boolean) body.get("isSeller");
            Long userId = null;
            
            if (content == null || content.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "回复内容不能为空"));
            }
            
            // 如果是商家回复，userId设为0；否则使用传入的userId
            if (isSeller != null && isSeller) {
                userId = 0L; // 0表示商家回复
            } else if (userIdObj != null && !userIdObj.toString().equals("0")) {
                userId = Long.valueOf(userIdObj.toString());
            }

            // 检查评价是否存在
            String checkSql = "SELECT COUNT(*) FROM evaluation WHERE id = ?";
            Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, evaluationId);
            if (count == null || count == 0) {
                return ResponseEntity.status(404).body(Map.of("message", "评价不存在"));
            }

            String sql = "INSERT INTO evaluation_reply (evaluation_id, user_id, content, date_submitted) VALUES (?, ?, ?, NOW())";
            int result = jdbcTemplate.update(sql, evaluationId, userId, content);

            if (result > 0) {
                return ResponseEntity.ok(Map.of("message", "回复成功"));
            } else {
                return ResponseEntity.status(500).body(Map.of("message", "回复失败"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "回复失败", "error", e.getMessage()));
        }
    }
}