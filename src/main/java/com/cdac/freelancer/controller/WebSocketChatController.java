package com.cdac.freelancer.controller;

import com.cdac.freelancer.dto.chat.ChatMessage;
import com.cdac.freelancer.model.Message;
import com.cdac.freelancer.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.time.Instant;

@Controller
@RequiredArgsConstructor
public class WebSocketChatController {

    private final MessageRepository messageRepository;
    private final SimpMessagingTemplate messagingTemplate;

    //  REAL-TIME MESSAGE SEND (PRIVATE + PROJECT-SCOPED)
    @MessageMapping("/chat.send")
    public void send(ChatMessage msg) {

        // 1️⃣ Save to database
        Message entity = new Message();
        entity.setSenderId(msg.getSenderId());
        entity.setRecipientId(msg.getRecipientId());
        entity.setProjectId(msg.getProjectId());
        entity.setContent(msg.getContent());
        entity.setRead(false);
        entity.setCreatedAt(Instant.now());
        messageRepository.save(entity);

        // 2️⃣ Send to recipient (private queue for that project)
        messagingTemplate.convertAndSend(
                "/queue/messages/" + msg.getRecipientId() + "/" + msg.getProjectId(),
                msg
        );

        // 3️⃣ Echo back to sender so both sides stay in sync
        messagingTemplate.convertAndSend(
                "/queue/messages/" + msg.getSenderId() + "/" + msg.getProjectId(),
                msg
        );
    }

    //  TYPING INDICATOR (PRIVATE + PROJECT-SCOPED)
    @MessageMapping("/chat.typing")
    public void typing(ChatMessage msg) {
        messagingTemplate.convertAndSend(
                "/queue/typing/" + msg.getRecipientId() + "/" + msg.getProjectId(),
                msg
        );
    }
}
