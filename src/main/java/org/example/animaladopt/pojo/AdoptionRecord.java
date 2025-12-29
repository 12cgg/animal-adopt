package org.example.animaladopt.pojo;

import java.time.LocalDateTime;

public class AdoptionRecord {
    private Long id;
    private Long userId;
    private Long petId;
    private Long sellerId;
    private LocalDateTime adoptionDate;
    private String status;

    // 构造函数
    public AdoptionRecord() {}

    public AdoptionRecord(Long id, Long userId, Long petId, Long sellerId, LocalDateTime adoptionDate, String status) {
        this.id = id;
        this.userId = userId;
        this.petId = petId;
        this.sellerId = sellerId;
        this.adoptionDate = adoptionDate;
        this.status = status;
    }

    // Getter 和 Setter 方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getPetId() {
        return petId;
    }

    public void setPetId(Long petId) {
        this.petId = petId;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public LocalDateTime getAdoptionDate() {
        return adoptionDate;
    }

    public void setAdoptionDate(LocalDateTime adoptionDate) {
        this.adoptionDate = adoptionDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}