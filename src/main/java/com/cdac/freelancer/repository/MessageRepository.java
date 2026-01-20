package com.cdac.freelancer.repository;

import com.cdac.freelancer.model.Message;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface MessageRepository extends MongoRepository<Message, String> {

    List<Message> findByRecipientId(String recipientId);

    List<Message> findByRecipientIdAndReadIsFalse(String recipientId);

    long countByRecipientIdAndReadIsFalse(String recipientId);

    // ✅ All messages where user is sender OR recipient, sorted by timestamp desc
    @Query(value = "{ $or: [ { senderId: ?0 }, { recipientId: ?0 } ] }", sort = "{ timestamp: -1 }")
    List<Message> findAllByUser(String userId);

    // ✅ Conversation between two users for a project sorted asc
    @Query(value = "{ projectId: ?0, $or: [ { senderId: ?1, recipientId: ?2 }, { senderId: ?2, recipientId: ?1 } ] }",
            sort = "{ timestamp: 1 }")
    List<Message> findByProjectIdAndParticipants(String projectId, String user1, String user2);
}
