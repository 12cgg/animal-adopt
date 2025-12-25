package org.example.animaladopt.pojo;

import java.time.LocalDateTime;

public class AdoptionRequest {
    private Long id;
    private String requestNumber;
    private Long userId;
    private Long petId;
    private String address;
    private String occupation;
    private String experience;
    private AdoptionStatus status;
    private String rejectionReason;
    private LocalDateTime submissionDate;
    private LocalDateTime updatedAt;

    public AdoptionRequest() {}

    public AdoptionRequest(Long id, String requestNumber, Long userId, Long petId, String address, String occupation, String experience, AdoptionStatus status, String rejectionReason, LocalDateTime submissionDate, LocalDateTime updatedAt) {
        this.id = id;
        this.requestNumber = requestNumber;
        this.userId = userId;
        this.petId = petId;
        this.address = address;
        this.occupation = occupation;
        this.experience = experience;
        this.status = status;
        this.rejectionReason = rejectionReason;
        this.submissionDate = submissionDate;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRequestNumber() { return requestNumber; }
    public void setRequestNumber(String requestNumber) { this.requestNumber = requestNumber; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getPetId() { return petId; }
    public void setPetId(Long petId) { this.petId = petId; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getOccupation() { return occupation; }
    public void setOccupation(String occupation) { this.occupation = occupation; }
    public String getExperience() { return experience; }
    public void setExperience(String experience) { this.experience = experience; }
    public AdoptionStatus getStatus() { return status; }
    public void setStatus(AdoptionStatus status) { this.status = status; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public LocalDateTime getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(LocalDateTime submissionDate) { this.submissionDate = submissionDate; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override public String toString() { return "AdoptionRequest{"+"id="+id+",requestNumber='"+requestNumber+"'}"; }
}

