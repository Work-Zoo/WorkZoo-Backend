package com.cdac.freelancer.repository;

import com.cdac.freelancer.model.Message;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface MessageRepository extends MongoRepository<Message, String> {

    // Get all messages for user
    List<Message> findByRecipientId(String recipientId);

    // Get unread messages
    List<Message> findByRecipientIdAndReadIsFalse(String recipientId);

    // Count unread
    long countByRecipientIdAndReadIsFalse(String recipientId);

    @Query("SELECT m FROM Message m WHERE m.senderId = :user OR m.recipientId = :user ORDER BY m.timestamp DESC")
    List<Message> findAllByUser(String user);

    @Query("SELECT m FROM Message m " +
            "WHERE m.projectId = :projectId " +
            "AND ((m.senderId = :userId AND m.recipientId = :peerId) " +
            "  OR (m.senderId = :peerId AND m.recipientId = :userId)) " +
            "ORDER BY m.createdAt ASC")
    List<Message> findByProjectIdAndParticipants(String projectId, String userId, String peerId);

    // ✅ MongoDB Conversation Query
    @Query(value = "{ projectId: ?0, $or: [ { senderId: ?1, recipientId: ?2 }, { senderId: ?2, recipientId: ?1 } ] }",
            sort = "{ timestamp: 1 }")
    List<Message> getConversation(String projectId, String user1, String user2);
}
