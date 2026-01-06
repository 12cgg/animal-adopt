package org.example.animaladopt.service;

import org.example.animaladopt.pojo.ConversationMessage;
import java.util.List;

public interface ConversationMessageService {
    ConversationMessage saveMessage(ConversationMessage message);
    List<ConversationMessage> getMessagesBetweenUsers(Long sellerId, Long userId);
    List<ConversationMessage> getUnreadMessages(Long sellerId, Long userId);
}