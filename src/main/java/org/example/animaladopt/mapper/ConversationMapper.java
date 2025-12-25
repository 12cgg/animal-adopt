package org.example.animaladopt.mapper;

import org.example.animaladopt.pojo.Conversation;
import org.example.animaladopt.pojo.ConversationMessage;

import java.util.List;

public interface ConversationMapper {
    List<Conversation> findByUserId(Long userId);
    Conversation findById(Long id);
    int insertConversation(Conversation conversation);
    int insertMessage(ConversationMessage message);
    List<ConversationMessage> findMessagesByConversationId(Long conversationId);
}

