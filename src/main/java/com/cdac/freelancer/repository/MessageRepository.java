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

    @Query("SELECT m FROM Message m WHERE m.projectId = :projectId AND " +
            "((m.senderId = :user1 AND m.recipientId = :user2) OR (m.senderId = :user2 AND m.recipientId = :user1)) " +
            "ORDER BY m.timestamp ASC")
    List<Message> getConversation(String projectId, String user1, String user2);


}
