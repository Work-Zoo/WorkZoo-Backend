package com.cdac.freelancer.service;

import com.cdac.freelancer.model.Notification;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification notify(User user, Notification.Type type, String title, String body) {
        Notification n = new Notification();
        n.setRecipientId(user.getId());
        n.setType(type);
        n.setTitle(title);
        n.setBody(body);
        return notificationRepository.save(n);
    }

    public List<Notification> getForUser(User user) {
        return notificationRepository.findByRecipientId(user.getId());
    }

    public List<Notification> getUnreadForUser(User user) {
        return notificationRepository.findByRecipientIdAndReadIsFalse(user.getId());
    }

    public void markAllRead(User user) {
        List<Notification> unread = notificationRepository.findByRecipientIdAndReadIsFalse(user.getId());
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }
}
