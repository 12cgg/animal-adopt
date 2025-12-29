package org.example.animaladopt.controller;

import org.example.animaladopt.mapper.AdoptionRecordMapper;
import org.example.animaladopt.pojo.AdoptionRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/adopted-pets")
@CrossOrigin(origins = "*")
public class AdoptionRecordController {

    @Autowired
    private AdoptionRecordMapper adoptionRecordMapper;

    /**
     * 获取用户已领养的宠物
     */
    @GetMapping("/user")
    public ResponseEntity<?> getUserAdoptedPets(@RequestParam Long userId) {
        try {
            List<AdoptionRecord> records = adoptionRecordMapper.findByUserId(userId);
            return ResponseEntity.ok(records);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "获取已领养宠物失败", "error", e.getMessage()));
        }
    }
}