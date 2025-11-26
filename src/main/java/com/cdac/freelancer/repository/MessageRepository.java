package com.cdac.freelancer.repository;

import com.cdac.freelancer.model.Message;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MessageRepository extends MongoRepository<Message, String> {

    List<Message> findByProjectIdAndSenderIdAndRecipientIdOrderBySentAtAsc(String projectId, String senderId, String recipientId);

    List<Message> findByRecipientIdAndReadIsFalse(String recipientId);
}
