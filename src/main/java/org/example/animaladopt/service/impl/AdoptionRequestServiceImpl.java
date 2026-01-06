package org.example.animaladopt.service.impl;

import org.example.animaladopt.mapper.AdoptionEnvPhotoMapper;
import org.example.animaladopt.mapper.AdoptionRequestMapper;
import org.example.animaladopt.pojo.AdoptionEnvPhoto;
import org.example.animaladopt.pojo.AdoptionRequest;
import org.example.animaladopt.service.AdoptionRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class AdoptionRequestServiceImpl implements AdoptionRequestService {

    @Autowired
    private AdoptionRequestMapper requestMapper;

    @Autowired
    private AdoptionEnvPhotoMapper envPhotoMapper;

    private final Path uploadRoot = new File("uploads/envphotos").toPath();

    @Override
    public AdoptionRequest submitRequest(AdoptionRequest request, MultipartFile[] envPhotos) throws Exception {
        // generate request number
        String reqNo = generateRequestNumber();
        request.setRequestNumber(reqNo);
        request.setSubmissionDate(LocalDateTime.now());
        request.setStatus(org.example.animaladopt.pojo.AdoptionStatus.PENDING);
        requestMapper.insert(request);

        Long requestId = request.getId();
        if (envPhotos != null && envPhotos.length > 0) {
            if (!Files.exists(uploadRoot)) {
                Files.createDirectories(uploadRoot);
            }
            for (MultipartFile file : envPhotos) {
                if (file == null || file.isEmpty()) continue;
                String original = file.getOriginalFilename();
                String ext = "";
                if (original != null && original.contains(".")) {
                    ext = original.substring(original.lastIndexOf('.'));
                }
                String filename = reqNo + "_" + UUID.randomUUID().toString() + ext;
                Path target = uploadRoot.resolve(filename);
                try {
                    Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException e) {
                    throw new IOException("Failed to store file " + original, e);
                }
                AdoptionEnvPhoto photo = new AdoptionEnvPhoto();
                photo.setRequestId(requestId);
                photo.setUrl(target.toAbsolutePath().toString());
                photo.setDescription(null);
                envPhotoMapper.insert(photo);
            }
        }
        return requestMapper.findById(requestId);
    }

    @Override
    public List<AdoptionRequest> findByUserId(Long userId) {
        return requestMapper.findByUserId(userId);
    }

    @Override
    public List<AdoptionRequest> findBySellerId(Long sellerId) {
        return requestMapper.findBySellerId(sellerId);
    }

    @Override
    public AdoptionRequest findById(Long id) {
        return requestMapper.findById(id);
    }

    @Override
    public AdoptionRequest updateStatus(Long id, String status, String rejectionReason) {
        AdoptionRequest r = requestMapper.findById(id);
        if (r == null) return null;
        r.setStatus(org.example.animaladopt.pojo.AdoptionStatus.valueOf(status));
        r.setRejectionReason(rejectionReason);
        r.setUpdatedAt(LocalDateTime.now());
        requestMapper.update(r);
        return requestMapper.findById(id);
    }

    private String generateRequestNumber() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return "REQ-" + LocalDateTime.now().format(fmt);
    }
}