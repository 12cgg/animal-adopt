package org.example.animaladopt.service;

import org.example.animaladopt.pojo.AdoptionRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AdoptionRequestService {
    AdoptionRequest submitRequest(AdoptionRequest request, MultipartFile[] envPhotos) throws Exception;
    List<AdoptionRequest> findByUserId(Long userId);
    List<AdoptionRequest> findBySellerId(Long sellerId);
    AdoptionRequest findById(Long id);
    AdoptionRequest updateStatus(Long id, String status, String rejectionReason);
}