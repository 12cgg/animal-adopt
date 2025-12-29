package org.example.animaladopt.pojo;

import java.time.LocalDateTime;

public class Evaluation {
    private Long id;
    private Long userId;
    private Long petId;
    private Integer healthRating;
    private Integer processRating;
    private Integer serviceRating;
    private String comment;
    private Integer likeCount;
    private LocalDateTime dateSubmitted;

    public Evaluation() {}
    public Evaluation(Long id, Long userId, Long petId, Integer healthRating, Integer processRating, Integer serviceRating, String comment, Integer likeCount, LocalDateTime dateSubmitted) {
        this.id = id; this.userId = userId; this.petId = petId; this.healthRating = healthRating; this.processRating = processRating; this.serviceRating = serviceRating; this.comment = comment; this.likeCount = likeCount; this.dateSubmitted = dateSubmitted; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getPetId() { return petId; }
    public void setPetId(Long petId) { this.petId = petId; }
    public Integer getHealthRating() { return healthRating; }
    public void setHealthRating(Integer healthRating) { this.healthRating = healthRating; }
    public Integer getProcessRating() { return processRating; }
    public void setProcessRating(Integer processRating) { this.processRating = processRating; }
    public Integer getServiceRating() { return serviceRating; }
    public void setServiceRating(Integer serviceRating) { this.serviceRating = serviceRating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public Integer getLikeCount() { return likeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }
    public LocalDateTime getDateSubmitted() { return dateSubmitted; }
    public void setDateSubmitted(LocalDateTime dateSubmitted) { this.dateSubmitted = dateSubmitted; }
    @Override public String toString() { return "Evaluation{"+"id="+id+"}"; }
}
