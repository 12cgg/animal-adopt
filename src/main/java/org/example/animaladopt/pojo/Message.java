package org.example.animaladopt.pojo;

import java.time.LocalDateTime;

public class Message {
    private Long id;
    private Long userId;
    private MessageType messageType;
    private String messageContent;
    private LocalDateTime dateSent;
    private Boolean isRead;

    public Message() {}

    public Message(Long id, Long userId, MessageType messageType, String messageContent, LocalDateTime dateSent, Boolean isRead) {
        this.id = id;
        this.userId = userId;
        this.messageType = messageType;
        this.messageContent = messageContent;
        this.dateSent = dateSent;
        this.isRead = isRead;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public MessageType getMessageType() { return messageType; }
    public void setMessageType(MessageType messageType) { this.messageType = messageType; }
    public String getMessageContent() { return messageContent; }
    public void setMessageContent(String messageContent) { this.messageContent = messageContent; }
    public LocalDateTime getDateSent() { return dateSent; }
    public void setDateSent(LocalDateTime dateSent) { this.dateSent = dateSent; }
    public Boolean getIsRead() { return isRead; }
    public void setIsRead(Boolean isRead) { this.isRead = isRead; }

    @Override public String toString() { return "Message{"+"id="+id+",type="+messageType+"}"; }
}

