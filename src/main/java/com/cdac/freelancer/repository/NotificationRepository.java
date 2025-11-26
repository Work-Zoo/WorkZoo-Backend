package com.cdac.freelancer.repository;

import com.cdac.freelancer.model.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NotificationRepository extends MongoRepository<Notification, String> {

    List<Notification> findByRecipientIdAndReadIsFalse(String recipientId);

    List<Notification> findByRecipientId(String recipientId);
}
