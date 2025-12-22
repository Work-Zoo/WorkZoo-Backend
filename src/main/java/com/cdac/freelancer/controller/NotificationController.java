package com.cdac.freelancer.controller;

import com.cdac.freelancer.dto.notification.NotificationResponse;
import com.cdac.freelancer.model.Message;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.repository.MessageRepository;
import com.cdac.freelancer.repository.UserRepository;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    public NotificationController(
            MessageRepository messageRepository,
            UserRepository userRepository
    ) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    // UNREAD COUNT
    @GetMapping("/unread-count")
    public long getUnreadCount(@AuthenticationPrincipal User user) {
        return messageRepository.countByRecipientIdAndReadIsFalse(user.getId());
    }

    // ALL NOTIFICATIONS
    @GetMapping
    public List<NotificationResponse> getAllNotifications(@AuthenticationPrincipal User user) {

        List<Message> messages = messageRepository.findByRecipientId(user.getId());

        return messages.stream().map(msg -> {
            User sender = userRepository.findById(msg.getSenderId()).orElse(null);

            return new NotificationResponse(
                    msg.getId(),
                    msg.getContent(),
                    sender != null ? sender.getFullName() : "Unknown",
                    msg.getCreatedAt(),
                    msg.getRead()
            );
        }).collect(Collectors.toList());
    }

    // MARK A MESSAGE AS READ
    @PostMapping("/mark-read/{id}")
    public void markRead(
            @PathVariable String id,
            @AuthenticationPrincipal User user
    ) {
        Message msg = messageRepository.findById(id).orElseThrow();
        if (!msg.getRecipientId().equals(user.getId())) return;
        msg.setRead(true);
        messageRepository.save(msg);
    }
}
