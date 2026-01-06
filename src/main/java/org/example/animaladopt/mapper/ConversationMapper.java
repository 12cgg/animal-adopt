package org.example.animaladopt.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.animaladopt.pojo.Conversation;
import org.example.animaladopt.pojo.ConversationMessage;
import org.example.animaladopt.pojo.User;

import java.util.List;

@Mapper
public interface ConversationMapper {
    List<Conversation> findByUserId(Long userId);
    Conversation findById(Long id);
    Conversation findByUserIdAndSellerId(Long userId, Long sellerId);
    int insertConversation(Conversation conversation);
    int insertMessage(ConversationMessage message);
    List<ConversationMessage> findMessagesByConversationId(Long conversationId);
    int markAsRead(Long conversationId);
    int updateLastUpdated(Long conversationId);
    
    // 新增方法：根据ID获取用户名和商家名
    String getUserNameById(Long userId);
    String getSellerNameById(Long sellerId);
    String getSellerAvatarById(Long sellerId);
    User getUserById(Long userId);
    
    // 新增方法：获取用户与商家之间的消息
    List<ConversationMessage> getMessagesBetweenUsers(@Param("sellerId") Long sellerId, @Param("userId") Long userId);

    // 新增方法：获取未读消息
    List<ConversationMessage> getUnreadMessages(@Param("sellerId") Long sellerId, @Param("userId") Long userId);
    int countUnreadBySellerId(Long sellerId);
    List<Conversation> getRecentBySellerId(@Param("sellerId") Long sellerId, @Param("limit") int limit);
}