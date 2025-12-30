package org.example.animaladopt.pojo;

import java.time.LocalDateTime;

public class Conversation {
    private Long id;
    private Long userId;
    private Long sellerId;
    private Boolean isUnread;
    private LocalDateTime lastUpdated;
    private String sellerName;
    private String sellerAvatar;

    public Conversation() {}
    public Conversation(Long id, Long userId, Long sellerId, Boolean isUnread, LocalDateTime lastUpdated) { this.id = id; this.userId = userId; this.sellerId = sellerId; this.isUnread = isUnread; this.lastUpdated = lastUpdated; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getSellerId() { return sellerId; }
    public void setSellerId(Long sellerId) { this.sellerId = sellerId; }
    public Boolean getIsUnread() { return isUnread; }
    public void setIsUnread(Boolean isUnread) { this.isUnread = isUnread; }
    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }
    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }
    public String getSellerAvatar() { return sellerAvatar; }
    public void setSellerAvatar(String sellerAvatar) { this.sellerAvatar = sellerAvatar; }
    @Override public String toString() { return "Conversation{"+"id="+id+"}"; }
}

