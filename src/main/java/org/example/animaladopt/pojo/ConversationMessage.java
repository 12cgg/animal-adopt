package org.example.animaladopt.pojo;

import java.time.LocalDateTime;

public class ConversationMessage {
    private Long id;
    private Long conversationId;
    private SenderType senderType;
    private Long senderId;
    private String messageContent;
    private LocalDateTime sentAt;
    private Boolean isRead;
    private String senderName; // 新增发送者名字字段
    private String senderAvatar; // 新增发送者头像字段

    public ConversationMessage() {}
    public ConversationMessage(Long id, Long conversationId, SenderType senderType, Long senderId, String messageContent, LocalDateTime sentAt, Boolean isRead) { this.id = id; this.conversationId = conversationId; this.senderType = senderType; this.senderId = senderId; this.messageContent = messageContent; this.sentAt = sentAt; this.isRead = isRead; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getConversationId() { return conversationId; }
    public void setConversationId(Long conversationId) { this.conversationId = conversationId; }
    public SenderType getSenderType() { return senderType; }
    public void setSenderType(SenderType senderType) { this.senderType = senderType; }
    public Long getSenderId() { return senderId; }
    public void setSenderId(Long senderId) { this.senderId = senderId; }
    public String getMessageContent() { return messageContent; }
    public void setMessageContent(String messageContent) { this.messageContent = messageContent; }
    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    public Boolean getIsRead() { return isRead; }
    public void setIsRead(Boolean isRead) { this.isRead = isRead; }
    // 新增getter和setter方法
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getSenderAvatar() { return senderAvatar; }
    public void setSenderAvatar(String senderAvatar) { this.senderAvatar = senderAvatar; }
    @Override public String toString() { return "ConversationMessage{"+"id="+id+"}"; }
}