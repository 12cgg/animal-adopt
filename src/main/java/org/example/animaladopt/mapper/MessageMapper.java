package org.example.animaladopt.mapper;

import org.example.animaladopt.pojo.Message;

import java.util.List;

public interface MessageMapper {
    List<Message> findByUserId(Long userId);
    int insert(Message message);
    int markAsRead(Long id);
}

