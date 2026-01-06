package org.example.animaladopt.controller;

import org.example.animaladopt.mapper.EvaluationMapper;
import org.example.animaladopt.pojo.Evaluation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.*;
import java.sql.Types;

@RestController
@RequestMapping("/api/sellers")
public class SellerEvaluationController {

    @Autowired
    private EvaluationMapper evaluationMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final Path evalUploadRoot = new File("uploads/evaluations").toPath();

    @GetMapping
    public List<Map<String, Object>> listSellers(@RequestParam(value = "q", required = false) String q) {
        String sql = "SELECT s.id, s.name, s.contact_info, s.location, si.url AS avatar, " +
                "(SELECT COUNT(*) FROM pet p WHERE p.seller_id = s.id) AS pet_count, " +
                "COALESCE((SELECT ROUND(AVG((e.health_rating + e.process_rating + e.service_rating) / 3.0), 1) " +
                " FROM evaluation e JOIN pet p ON e.pet_id = p.id WHERE p.seller_id = s.id), 0.0) AS avg_rating, " +
                "(SELECT COUNT(*) FROM evaluation e JOIN pet p ON e.pet_id = p.id WHERE p.seller_id = s.id) AS review_count " +
                "FROM seller s LEFT JOIN seller_image si ON s.id = si.seller_id WHERE 1=1";
        List<Object> params = new ArrayList<>();
        if (q != null && !q.trim().isEmpty()) {
            sql += " AND s.name LIKE ?";
            params.add("%" + q.trim() + "%");
        }
        sql += " ORDER BY s.id DESC LIMIT 100";
        return jdbcTemplate.queryForList(sql, params.toArray());
    }

    @GetMapping("/{sellerId}")
    public Map<String, Object> getSeller(@PathVariable Long sellerId) {
        String sql = "SELECT s.id, s.name, s.contact_info as contactInfo, s.location, s.profile_pic as profilePic, si.url AS avatar, " +
                "(SELECT COUNT(*) FROM pet p WHERE p.seller_id = s.id) AS pet_count, " +
                "COALESCE((SELECT ROUND(AVG((e.health_rating + e.process_rating + e.service_rating) / 3.0), 1) " +
                " FROM evaluation e JOIN pet p ON e.pet_id = p.id WHERE p.seller_id = s.id), 0.0) AS avg_rating, " +
                "(SELECT COUNT(*) FROM evaluation e JOIN pet p ON e.pet_id = p.id WHERE p.seller_id = s.id) AS review_count " +
                "FROM seller s LEFT JOIN seller_image si ON s.id = si.seller_id WHERE s.id = ?";
        
        List<Map<String, Object>> result = jdbcTemplate.queryForList(sql, sellerId);
        
        if (result.isEmpty()) {
            Map<String, Object> emptySeller = new HashMap<>();
            emptySeller.put("id", sellerId);
            emptySeller.put("name", "商家 " + sellerId);
            emptySeller.put("contactInfo", "");
            emptySeller.put("location", "");
            emptySeller.put("profilePic", null);
            emptySeller.put("avatar", null);
            emptySeller.put("intro", "该商家暂无简介");
            emptySeller.put("pet_count", 0);
            emptySeller.put("avg_rating", 0.0);
            emptySeller.put("review_count", 0);
            return emptySeller;
        }
        
        Map<String, Object> sellerData = result.get(0);
        // 添加默认简介信息，如果数据库中没有的话
        sellerData.put("intro", "专业宠物服务提供者，致力于为每只宠物找到温暖的家");
        return sellerData;
    }

    @GetMapping("/{sellerId}/evaluations")
    public Map<String, Object> getBySeller(@PathVariable Long sellerId) {
        List<Evaluation> items = evaluationMapper.findBySellerId(sellerId);
        Double avg = evaluationMapper.getAverageRatingBySellerId(sellerId);
        Map<String, Object> r = new HashMap<>();
        r.put("average", avg == null ? 0.0 : avg);
        r.put("items", items);
        return r;
    }

    @PostMapping("/{sellerId}/evaluations")
    public Map<String, Object> postEvaluation(@PathVariable Long sellerId, @RequestBody Evaluation ev) {
        // Basic validation
        if (ev == null) return Collections.singletonMap("error", "invalid payload");
        // Use sellerId to validate if needed, or just ignore it if petId is sufficient
        // For now we just log it or ignore it to avoid unused warning if we were using a logger

        if (ev.getUserId() == null || ev.getPetId() == null) {
            return Collections.singletonMap("error", "petId and userId are required");
        }
        // verify this user has an APPROVED adoption for this pet
        Integer cnt = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM adoption_request WHERE pet_id = ? AND user_id = ? AND status = 'APPROVED'", Integer.class,
                ev.getPetId(), ev.getUserId());
        if (cnt == null || cnt <= 0) {
            return Collections.singletonMap("error", "只有已成功领养该宠物的用户才能发布评价");
        }

        ev.setDateSubmitted(LocalDateTime.now());
        if (ev.getLikeCount() == null) ev.setLikeCount(0);
        evaluationMapper.insert(ev);
        return Collections.singletonMap("id", ev.getId());
    }

    @PostMapping("/evaluations/{id}/like")
    public Map<String, Object> like(@PathVariable Long id) {
        evaluationMapper.incLike(id);
        return Collections.singletonMap("ok", true);
    }

    // Upload media files for evaluations. Returns JSON list of URLs.
    @PostMapping(path = "/evaluations/upload", consumes = {"multipart/form-data"})
    public List<String> uploadMedia(@RequestParam(value = "files", required = false) MultipartFile[] files) throws IOException {
        List<String> urls = new ArrayList<>();
        if (files == null || files.length == 0) return urls;
        if (!Files.exists(evalUploadRoot)) Files.createDirectories(evalUploadRoot);
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) continue;
            String original = file.getOriginalFilename();
            String ext = "";
            if (original != null && original.contains(".")) ext = original.substring(original.lastIndexOf('.'));
            String filename = "EV-" + UUID.randomUUID().toString() + ext;
            Path target = evalUploadRoot.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            urls.add("/uploads/evaluations/" + filename);
        }
        return urls;
    }

    // Replies for an evaluation using jdbcTemplate and a simple reply table 'evaluation_reply'
    @GetMapping("/evaluations/{evaluationId}/replies")
    public List<Map<String, Object>> getReplies(@PathVariable Long evaluationId) {
        String sql = "SELECT er.id, er.evaluation_id, er.user_id, er.content, er.date_submitted, ua.username as user_name " +
                "FROM evaluation_reply er " +
                "LEFT JOIN user_account ua ON er.user_id = ua.id " +
                "WHERE er.evaluation_id = ? " +
                "ORDER BY er.date_submitted ASC";
        return jdbcTemplate.queryForList(sql, evaluationId);
    }

    @PostMapping("/evaluations/{evaluationId}/replies")
    public Map<String, Object> postReply(@PathVariable Long evaluationId, @RequestBody Map<String, Object> body) {
        // body expects: { userId: number, content: string, isSeller: boolean }
        if (body == null || body.get("content") == null) {
            return Collections.singletonMap("error", "content required");
        }
        
        Long userId = null;
        Boolean isSeller = (Boolean) body.get("isSeller");
        String content = String.valueOf(body.get("content"));
        
        // 如果是商家回复，userId设为0；否则使用传入的userId
        if (isSeller != null && isSeller) {
            userId = 0L; // 0表示商家回复
        } else {
            Object userIdObj = body.get("userId");
            if (userIdObj != null && !userIdObj.toString().equals("0")) {
                userId = Long.valueOf(userIdObj.toString());
            }
        }
        
        String sql = "INSERT INTO evaluation_reply (evaluation_id, user_id, content, date_submitted) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        final Long finalUserId = userId; // capture for lambda (must be final/effectively final)
        jdbcTemplate.update(conn -> {
            java.sql.PreparedStatement ps = conn.prepareStatement(sql, new String[]{"id"});
            ps.setLong(1, evaluationId);
            if (finalUserId == null) {
                ps.setNull(2, Types.BIGINT);
            } else {
                ps.setLong(2, finalUserId);
            }
            ps.setString(3, content);
            ps.setObject(4, LocalDateTime.now());
            return ps;
        }, keyHolder);
        Number key = keyHolder.getKey();
        return Collections.singletonMap("id", key == null ? null : key.longValue());
    }
}
