package org.example.animaladopt.mapper;

import org.example.animaladopt.pojo.ConversationMessage;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ConversationMessageMapper {

    @Insert("INSERT INTO conversation_message (conversation_id, sender_type, sender_id, message_content, sent_at, is_read) " +
            "VALUES (#{conversationId}, #{senderType}, #{senderId}, #{messageContent}, #{sentAt}, #{isRead})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ConversationMessage message);

    @Select("SELECT cm.id, cm.conversation_id, cm.sender_type, cm.sender_id, cm.message_content, cm.sent_at, cm.is_read, " +
            "CASE WHEN cm.sender_type = 'USER' THEN ua.username WHEN cm.sender_type = 'SELLER' THEN s.name ELSE '未知用户' END AS senderName, " +
            "CASE WHEN cm.sender_type = 'USER' THEN ua.profile_pic WHEN cm.sender_type = 'SELLER' THEN COALESCE(si.url, s.profile_pic) ELSE NULL END AS senderAvatar " +
            "FROM conversation_message cm " +
            "JOIN conversation c ON cm.conversation_id = c.id " +
            "LEFT JOIN user_account ua ON (cm.sender_type = 'USER' AND cm.sender_id = ua.id) " +
            "LEFT JOIN seller s ON (cm.sender_type = 'SELLER' AND cm.sender_id = s.id) " +
            "LEFT JOIN seller_image si ON (cm.sender_type = 'SELLER' AND cm.sender_id = si.seller_id) " +
            "WHERE c.seller_id = #{sellerId} AND c.user_id = #{userId} ORDER BY cm.sent_at ASC")
    List<ConversationMessage> getMessagesBetweenUsers(@Param("sellerId") Integer sellerId, @Param("userId") Integer userId);

    @Select("SELECT * FROM conversation_message WHERE sender_id = #{userId} AND receiver_id = #{sellerId} AND is_read = false")
    List<ConversationMessage> getUnreadMessages(@Param("sellerId") Integer sellerId, @Param("userId") Integer userId);
}