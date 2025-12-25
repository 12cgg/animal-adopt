package org.example.animaladopt.controller;

import org.example.animaladopt.pojo.AdoptionRequest;
import org.example.animaladopt.service.AdoptionRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/adoption-requests")
public class AdoptionRequestController {

    @Autowired
    private AdoptionRequestService service;

    @PostMapping(consumes = {"multipart/form-data"})
    public ResponseEntity<?> submitRequest(
            @RequestPart("data") AdoptionRequest request,
            @RequestPart(value = "files", required = false) MultipartFile[] files
    ) {
        try {
            AdoptionRequest saved = service.submitRequest(request, files);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AdoptionRequest>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(service.findByUserId(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AdoptionRequest> getById(@PathVariable Long id) {
        AdoptionRequest r = service.findById(id);
        if (r == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(r);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<AdoptionRequest> updateStatus(@PathVariable Long id, @RequestParam String status, @RequestParam(required = false) String reason) {
        AdoptionRequest updated = service.updateStatus(id, status, reason);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }
}

