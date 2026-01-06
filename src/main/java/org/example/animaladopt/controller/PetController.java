package org.example.animaladopt.controller;

import org.example.animaladopt.mapper.PetImageMapper;
import org.example.animaladopt.mapper.PetMapper;
import org.example.animaladopt.mapper.PetTypeMapper;
import org.example.animaladopt.mapper.VaccinationRecordMapper;
import org.example.animaladopt.pojo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Date;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PetController {

    @Autowired(required = false)
    private PetMapper petMapper;

    @Autowired(required = false)
    private PetTypeMapper petTypeMapper;

    @Autowired(required = false)
    private PetImageMapper petImageMapper;

    @Autowired(required = false)
    private VaccinationRecordMapper vaccinationRecordMapper;

    /**
     * 获取所有宠物类型
     */
    @GetMapping("/pet-types")
    public ResponseEntity<?> getPetTypes() {
        try {
            if (petTypeMapper == null) {
                return ResponseEntity.status(503).body(Map.of("message", "Service unavailable"));
            }
            List<PetType> types = petTypeMapper.findAll();
            return ResponseEntity.ok(types);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Failed to fetch pet types", "error", e.getMessage()));
        }
    }

    /**
     * 获取宠物列表（支持筛选）
     */
    @GetMapping("/pets")
    public ResponseEntity<?> getPets(
            @RequestParam(required = false) Integer typeId,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) Integer adoptedStatus,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String breed,
            @RequestParam(required = false) String healthStatus
    ) {
        try {
            if (petMapper == null) {
                return ResponseEntity.status(503).body(Map.of("message", "Service unavailable"));
            }

            Map<String, Object> filters = new HashMap<>();
            if (typeId != null) filters.put("typeId", typeId);
            if (minAge != null) filters.put("minAge", minAge);
            if (maxAge != null) filters.put("maxAge", maxAge);
            if (gender != null && !gender.isEmpty()) filters.put("gender", gender);
            if (adoptedStatus != null) filters.put("adoptedStatus", adoptedStatus);
            if (name != null && !name.isEmpty()) filters.put("name", name);
            if (breed != null && !breed.isEmpty()) filters.put("breed", breed);
            if (healthStatus != null && !healthStatus.isEmpty()) filters.put("healthStatus", healthStatus);

            List<Pet> pets = petMapper.findByFilters(filters);
            return ResponseEntity.ok(pets);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Failed to fetch pets", "error", e.getMessage()));
        }
    }

    /**
     * 获取卖家的宠物列表
     */
    @GetMapping("/pets/seller/{sellerId}")
    public ResponseEntity<?> getPetsBySeller(@PathVariable Long sellerId) {
        try {
            if (petMapper == null) {
                return ResponseEntity.status(503).body(Map.of("message", "Service unavailable"));
            }

            List<Pet> pets = petMapper.findBySellerId(sellerId);
            return ResponseEntity.ok(pets);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Failed to fetch pets for seller", "error", e.getMessage()));
        }
    }

    /**
     * 获取单个宠物详情
     */
    @GetMapping("/pets/{id}")
    public ResponseEntity<?> getPetDetails(@PathVariable Long id) {
        try {
            if (petMapper == null) {
                return ResponseEntity.status(503).body(Map.of("message", "Service unavailable"));
            }

            Pet pet = petMapper.findById(id);
            if (pet == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Pet not found"));
            }

            PetDetails details = new PetDetails();
            details.setPet(pet);

            // 获取宠物图片
            if (petImageMapper != null) {
                List<PetImage> images = petImageMapper.findByPetId(id);
                details.setImages(images);
            }

            // 获取疫苗记录
            if (vaccinationRecordMapper != null) {
                List<VaccinationRecord> records = vaccinationRecordMapper.findByPetId(id);
                details.setVaccinationRecords(records);
            }

            return ResponseEntity.ok(details);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Failed to fetch pet details", "error", e.getMessage()));
        }
    }

    /**
     * 创建新宠物
     */
    @PostMapping("/pets")
    public ResponseEntity<?> createPet(@RequestBody Pet pet) {
        try {
            if (petMapper == null) {
                return ResponseEntity.status(503).body(Map.of("message", "Service unavailable"));
            }

            int result = petMapper.insert(pet);
            if (result > 0) {
                return ResponseEntity.status(201).body(pet);
            } else {
                return ResponseEntity.status(500).body(Map.of("message", "Failed to create pet"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Failed to create pet", "error", e.getMessage()));
        }
    }

    /**
     * 创建新宠物（支持图片和疫苗记录上传）
     */
    @PostMapping(value = "/pets", consumes = "multipart/form-data")
    public ResponseEntity<?> createPetWithMedia(
            @RequestPart("data") String petDataJson,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @RequestPart(value = "vaccinationRecords", required = false) List<MultipartFile> vaccinationRecordFiles) {
        try {
            if (petMapper == null) {
                return ResponseEntity.status(503).body(Map.of("message", "Service unavailable"));
            }

            // 解析宠物数据
            ObjectMapper objectMapper = new ObjectMapper();
            Pet pet = objectMapper.readValue(petDataJson, Pet.class);

            // 插入宠物基本信息
            int result = petMapper.insert(pet);
            if (result <= 0) {
                return ResponseEntity.status(500).body(Map.of("message", "Failed to create pet"));
            }

            // 处理图片上传
            if (images != null && !images.isEmpty()) {
                for (int i = 0; i < images.size(); i++) {
                    MultipartFile image = images.get(i);
                    if (!image.isEmpty()) {
                        // 确保上传目录存在
                        Path uploadDir = Paths.get("uploads/images").toAbsolutePath();
                        if (!Files.exists(uploadDir)) {
                            Files.createDirectories(uploadDir);
                        }

                        // 生成唯一文件名
                        String originalFilename = image.getOriginalFilename();
                        String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf('.')) : ".jpg";
                        String filename = "pet_" + pet.getId() + "_" + System.currentTimeMillis() + "_" + i + extension;
                        Path filePath = uploadDir.resolve(filename);

                        // 保存文件
                        image.transferTo(filePath);

                        // 保存图片记录到数据库
                        PetImage petImage = new PetImage();
                        petImage.setPetId(pet.getId());
                        petImage.setUrl("/uploads/images/" + filename);
                        petImage.setCaption("图片" + (i + 1));
                        petImage.setIsPrimary(i == 0); // 第一张作为主图
                        if (petImageMapper != null) {
                            petImageMapper.insert(petImage);
                        }
                    }
                }
            }

            // 处理疫苗记录（如果作为文件上传）
            if (vaccinationRecordFiles != null && !vaccinationRecordFiles.isEmpty()) {
                for (int i = 0; i < vaccinationRecordFiles.size(); i++) {
                    MultipartFile recordFile = vaccinationRecordFiles.get(i);
                    if (!recordFile.isEmpty()) {
                        // 这里可以保存疫苗记录文件到特定位置
                        // 或者解析文件内容存入数据库
                        // 为简化，这里只记录文件名
                        VaccinationRecord record = new VaccinationRecord();
                        record.setPetId(pet.getId());
                        record.setVaccineName("疫苗记录" + (i + 1));
                        record.setDateAdministered(java.time.LocalDate.now());
                        record.setNotes("文件: " + recordFile.getOriginalFilename());
                        if (vaccinationRecordMapper != null) {
                            vaccinationRecordMapper.insert(record);
                        }
                    }
                }
            }

            // 返回完整的宠物信息
            PetDetails details = new PetDetails();
            details.setPet(pet);
            if (petImageMapper != null) {
                details.setImages(petImageMapper.findByPetId(pet.getId()));
            }
            if (vaccinationRecordMapper != null) {
                details.setVaccinationRecords(vaccinationRecordMapper.findByPetId(pet.getId()));
            }

            return ResponseEntity.status(201).body(details);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Failed to create pet with media", "error", e.getMessage()));
        }
    }

    /**
     * 更新宠物信息
     */
    @PutMapping("/pets/{id}")
    public ResponseEntity<?> updatePet(@PathVariable Long id, @RequestBody Pet pet) {
        try {
            if (petMapper == null) {
                return ResponseEntity.status(503).body(Map.of("message", "Service unavailable"));
            }

            // 获取现有宠物信息以确保ID匹配
            Pet existingPet = petMapper.findById(id);
            if (existingPet == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Pet not found"));
            }

            pet.setId(id);
            // 保留卖家ID不变
            pet.setSeller(existingPet.getSeller());
            int result = petMapper.update(pet);
            if (result > 0) {
                return ResponseEntity.ok(pet);
            } else {
                return ResponseEntity.status(500).body(Map.of("message", "Failed to update pet"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Failed to update pet", "error", e.getMessage()));
        }
    }
    
    /**
     * 更新宠物信息（支持图片和疫苗记录上传）
     */
    @PutMapping(value = "/pets/{id}", consumes = "multipart/form-data")
    public ResponseEntity<?> updatePetWithMedia(
            @PathVariable Long id,
            @RequestPart("data") String petDataJson,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @RequestPart(value = "vaccinationRecords", required = false) List<MultipartFile> vaccinationRecordFiles) {
        try {
            if (petMapper == null) {
                return ResponseEntity.status(503).body(Map.of("message", "Service unavailable"));
            }

            // 获取现有宠物信息
            Pet existingPet = petMapper.findById(id);
            if (existingPet == null) {
                return ResponseEntity.status(404).body(Map.of("message", "Pet not found"));
            }

            // 解析更新的宠物数据
            ObjectMapper objectMapper = new ObjectMapper();
            Pet updatedPet = objectMapper.readValue(petDataJson, Pet.class);
            
            // 保留原有ID和卖家信息
            updatedPet.setId(id);
            updatedPet.setSeller(existingPet.getSeller());

            // 更新宠物基本信息
            int result = petMapper.update(updatedPet);
            if (result <= 0) {
                return ResponseEntity.status(500).body(Map.of("message", "Failed to update pet"));
            }

            // 处理图片上传
            if (images != null && !images.isEmpty()) {
                // 先删除旧的图片记录
                if (petImageMapper != null) {
                    petImageMapper.deleteByPetId(id);
                }
                
                for (int i = 0; i < images.size(); i++) {
                    MultipartFile image = images.get(i);
                    if (!image.isEmpty()) {
                        // 确保上传目录存在
                        Path uploadDir = Paths.get("uploads/images").toAbsolutePath();
                        if (!Files.exists(uploadDir)) {
                            Files.createDirectories(uploadDir);
                        }

                        // 生成唯一文件名
                        String originalFilename = image.getOriginalFilename();
                        String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf('.')) : ".jpg";
                        String filename = "pet_" + updatedPet.getId() + "_" + System.currentTimeMillis() + "_" + i + extension;
                        Path filePath = uploadDir.resolve(filename);

                        // 保存文件
                        image.transferTo(filePath);

                        // 保存图片记录到数据库
                        PetImage petImage = new PetImage();
                        petImage.setPetId(updatedPet.getId());
                        petImage.setUrl("/uploads/images/" + filename);
                        petImage.setCaption("图片" + (i + 1));
                        petImage.setIsPrimary(i == 0); // 第一张作为主图
                        if (petImageMapper != null) {
                            petImageMapper.insert(petImage);
                        }
                    }
                }
            }

            // 处理疫苗记录
            if (vaccinationRecordFiles != null && !vaccinationRecordFiles.isEmpty()) {
                // 先删除旧的疫苗记录
                if (vaccinationRecordMapper != null) {
                    vaccinationRecordMapper.deleteByPetId(id);
                }
                
                for (int i = 0; i < vaccinationRecordFiles.size(); i++) {
                    MultipartFile recordFile = vaccinationRecordFiles.get(i);
                    if (!recordFile.isEmpty()) {
                        VaccinationRecord record = new VaccinationRecord();
                        record.setPetId(updatedPet.getId());
                        record.setVaccineName("疫苗记录" + (i + 1));
                        record.setDateAdministered(java.time.LocalDate.now());
                        record.setNotes("文件: " + recordFile.getOriginalFilename());
                        if (vaccinationRecordMapper != null) {
                            vaccinationRecordMapper.insert(record);
                        }
                    }
                }
            }

            // 返回完整的宠物信息
            PetDetails details = new PetDetails();
            details.setPet(updatedPet);
            if (petImageMapper != null) {
                details.setImages(petImageMapper.findByPetId(updatedPet.getId()));
            }
            if (vaccinationRecordMapper != null) {
                details.setVaccinationRecords(vaccinationRecordMapper.findByPetId(updatedPet.getId()));
            }

            return ResponseEntity.ok(details);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Failed to update pet with media", "error", e.getMessage()));
        }
    }

    /**
     * 删除宠物
     */
    @DeleteMapping("/pets/{id}")
    public ResponseEntity<?> deletePet(@PathVariable Long id) {
        try {
            if (petMapper == null) {
                return ResponseEntity.status(503).body(Map.of("message", "Service unavailable"));
            }

            int result = petMapper.deleteById(id);
            if (result > 0) {
                return ResponseEntity.ok(Map.of("message", "Pet deleted successfully"));
            } else {
                return ResponseEntity.status(404).body(Map.of("message", "Pet not found"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "Failed to delete pet", "error", e.getMessage()));
        }
    }
}