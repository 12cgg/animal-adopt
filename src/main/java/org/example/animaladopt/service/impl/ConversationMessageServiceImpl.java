package org.example.animaladopt.service.impl;

import org.example.animaladopt.mapper.ConversationMapper;
import org.example.animaladopt.pojo.ConversationMessage;
import org.example.animaladopt.pojo.SenderType;
import org.example.animaladopt.service.ConversationMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ConversationMessageServiceImpl implements ConversationMessageService {

    @Autowired
    private ConversationMapper conversationMapper;

    @Override
    public ConversationMessage saveMessage(ConversationMessage message) {
        // 设置发送时间
        message.setSentAt(LocalDateTime.now());
        message.setIsRead(false);
        
        // 保存消息
        conversationMapper.insertMessage(message);
        return message;
    }

    @Override
    public List<ConversationMessage> getMessagesBetweenUsers(Long sellerId, Long userId) {
        // 获取两个用户之间的所有消息
        return conversationMapper.getMessagesBetweenUsers(sellerId, userId);
    }

    @Override
    public List<ConversationMessage> getUnreadMessages(Long sellerId, Long userId) {
        return conversationMapper.getUnreadMessages(sellerId, userId);
    }
}