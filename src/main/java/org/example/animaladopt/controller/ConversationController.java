package org.example.animaladopt.controller;

import org.example.animaladopt.mapper.ConversationMapper;
import org.example.animaladopt.pojo.Conversation;
import org.example.animaladopt.pojo.ConversationMessage;
import org.example.animaladopt.pojo.SenderType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/conversations")
@CrossOrigin(origins = "*")
public class ConversationController {

    @Autowired
    private ConversationMapper conversationMapper;

    /**
     * 获取用户的所有对话列表
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserConversations(@PathVariable Long userId) {
        try {
            List<Conversation> conversations = conversationMapper.findByUserId(userId);
            return ResponseEntity.ok(conversations);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "获取用户对话列表失败", "error", e.getMessage()));
        }
    }

    /**
     * 创建或获取对话
     */
    @PostMapping
    public ResponseEntity<?> createOrGetConversation(@RequestBody Map<String, Object> body) {
        try {
            Long userId = Long.valueOf(String.valueOf(body.get("user_id")));
            Long sellerId = Long.valueOf(String.valueOf(body.get("seller_id")));

            // 检查是否已存在对话
            Conversation existing = conversationMapper.findByUserIdAndSellerId(userId, sellerId);
            if (existing != null) {
                return ResponseEntity.ok(existing);
            }

            // 创建新对话
            Conversation conversation = new Conversation();
            conversation.setUserId(userId);
            conversation.setSellerId(sellerId);
            conversation.setIsUnread(false);
            conversation.setLastUpdated(LocalDateTime.now());
            conversationMapper.insertConversation(conversation);

            return ResponseEntity.ok(conversation);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "创建或获取对话失败", "error", e.getMessage()));
        }
    }

    /**
     * 获取对话详情和消息
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getConversation(@PathVariable Long id) {
        try {
            Conversation conversation = conversationMapper.findById(id);
            if (conversation == null) {
                return ResponseEntity.notFound().build();
            }
            List<ConversationMessage> messages = conversationMapper.findMessagesByConversationId(id);
            
            Map<String, Object> result = new HashMap<>();
            result.put("conversation", conversation);
            result.put("messages", messages);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "获取对话详情失败", "error", e.getMessage()));
        }
    }

    /**
     * 获取对话消息列表
     */
    @GetMapping("/{id}/messages")
    public ResponseEntity<?> getMessages(@PathVariable Long id) {
        try {
            List<ConversationMessage> messages = conversationMapper.findMessagesByConversationId(id);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "获取对话消息失败", "error", e.getMessage()));
        }
    }

    /**
     * 发送消息
     */
    @PostMapping("/{id}/messages")
    public ResponseEntity<?> sendMessage(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        try {
            String content = String.valueOf(body.get("content"));
            String senderTypeStr = String.valueOf(body.getOrDefault("sender_type", "USER"));
            Long senderId = Long.valueOf(String.valueOf(body.get("sender_id")));

            ConversationMessage message = new ConversationMessage();
            message.setConversationId(id);
            message.setMessageContent(content);
            message.setSenderType(SenderType.valueOf(senderTypeStr));
            message.setSenderId(senderId);
            message.setSentAt(LocalDateTime.now());
            message.setIsRead(false);

            conversationMapper.insertMessage(message);
            conversationMapper.updateLastUpdated(id);
            
            // 标记对话为未读（对于接收方）
            Conversation conv = conversationMapper.findById(id);
            if (conv != null) {
                conv.setIsUnread(true);
            }

            return ResponseEntity.ok(message);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "发送消息失败", "error", e.getMessage()));
        }
    }

    /**
     * 标记对话为已读
     */
    @PutMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(@PathVariable Long id) {
        try {
            conversationMapper.markAsRead(id);
            return ResponseEntity.ok(Map.of("success", true));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("message", "标记已读失败", "error", e.getMessage()));
        }
    }
}
