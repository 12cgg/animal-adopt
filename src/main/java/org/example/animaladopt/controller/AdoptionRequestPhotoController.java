package org.example.animaladopt.controller;

import org.example.animaladopt.mapper.AdoptionEnvPhotoMapper;
import org.example.animaladopt.pojo.AdoptionEnvPhoto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/adoption-requests")
public class AdoptionRequestPhotoController {

    @Autowired
    private AdoptionEnvPhotoMapper adoptionEnvPhotoMapper;

    @GetMapping("/{requestId}/photos")
    public ResponseEntity<?> getRequestPhotos(@PathVariable Long requestId) {
        try {
            List<AdoptionEnvPhoto> photos = adoptionEnvPhotoMapper.findByRequestId(requestId);
            return ResponseEntity.ok(photos);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "获取环境照片失败", "error", e.getMessage()));
        }
    }
}