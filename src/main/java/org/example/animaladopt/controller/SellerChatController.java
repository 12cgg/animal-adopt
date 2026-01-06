package org.example.animaladopt.controller;

import org.example.animaladopt.pojo.Conversation;
import org.example.animaladopt.pojo.ConversationMessage;
import org.example.animaladopt.pojo.Seller;
import org.example.animaladopt.pojo.User;
import org.example.animaladopt.service.ConversationMessageService;
import org.example.animaladopt.service.SellerService;
import org.example.animaladopt.service.UserService;
import org.example.animaladopt.service.TokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class SellerChatController {

    @Autowired
    private ConversationMessageService conversationMessageService;

    @Autowired
    private UserService userService;

    @Autowired
    private SellerService sellerService;

    @Autowired
    private TokenService tokenService;

    // 获取用户列表（供卖家查看可以聊天的用户）
    @GetMapping("/users")
    public List<User> getUsers() {
        // 返回所有普通用户（非卖家）
        return userService.getAllUsers();
    }

    // 获取与特定用户的消息记录
    @GetMapping("/messages/{userId}")
    public ResponseEntity<?> getMessages(@PathVariable Long userId, HttpServletRequest request) {
        // 获取当前登录卖家与指定用户的所有消息
        Long sellerId = getCurrentSellerId(request);
        if (sellerId == null) {
            // 如果无法获取卖家ID，返回错误
            return ResponseEntity.status(403).body(Map.of("message", "仅限卖家访问"));
        }
        List<ConversationMessage> messages = conversationMessageService.getMessagesBetweenUsers(sellerId, userId);
        return ResponseEntity.ok(messages);
    }

    // 发送消息
    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(@RequestBody ConversationMessage message, HttpServletRequest request) {
        // 设置发送者为卖家
        Long sellerId = getCurrentSellerId(request);
        if (sellerId == null) {
            return ResponseEntity.status(403).body(Map.of("message", "仅限卖家访问"));
        }
        message.setSenderId(sellerId);
        message.setSenderType(org.example.animaladopt.pojo.SenderType.SELLER);
        // 注意：这里需要根据实际的conversationId来发送消息
        // 首先需要获取或创建一个conversation
        ConversationMessage savedMessage = conversationMessageService.saveMessage(message);
        return ResponseEntity.ok(savedMessage);
    }

    // 获取当前卖家ID的辅助方法
    private Long getCurrentSellerId(HttpServletRequest request) {
        // 从请求头中获取token，然后解析出卖家ID
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            // 使用TokenService解析token获取卖家ID
            Seller seller = tokenService.getSellerByToken(token);
            if (seller != null) {
                return seller.getId();
            }
        }
        // 如果无法从token获取卖家ID，返回null
        return null;
    }
}