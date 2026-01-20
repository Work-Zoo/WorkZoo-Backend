package com.cdac.freelancer.controller;

import com.cdac.freelancer.dto.chat.ChatMessage;
import com.cdac.freelancer.dto.message.MessageResponse;
import com.cdac.freelancer.exception.ResourceNotFoundException;
import com.cdac.freelancer.model.Message;
import com.cdac.freelancer.model.Project;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.repository.MessageRepository;
import com.cdac.freelancer.repository.ProjectRepository;
import com.cdac.freelancer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.Instant;

@Controller
@RequiredArgsConstructor
public class WebSocketChatController {

    private final MessageRepository messageRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    //  REAL-TIME MESSAGE SEND (PRIVATE + PROJECT-SCOPED)
    @MessageMapping("/chat.send")
    public void send(ChatMessage msg, Principal principal) {

        // Derive authenticated sender from WebSocket principal (email)
        String senderEmail = principal != null ? principal.getName() : null;
        if (senderEmail == null) {
            return;
        }

        User sender = userRepository.findByEmail(senderEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Sender not found"));

        User recipient = userRepository.findById(msg.getRecipientId())
                .orElseThrow(() -> new ResourceNotFoundException("Recipient not found"));

        Project project = projectRepository.findById(msg.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        Message entity = new Message();
        entity.setSenderId(sender.getId());
        entity.setRecipientId(recipient.getId());
        entity.setProjectId(project.getId());
        entity.setContent(msg.getContent());
        entity.setTimestamp(Instant.now());
        entity.setRead(false);
        Message saved = messageRepository.save(entity);

        MessageResponse dto = new MessageResponse();
        dto.setId(saved.getId());
        dto.setSenderId(saved.getSenderId());
        dto.setSenderName(sender.getFullName());
        dto.setRecipientId(saved.getRecipientId());
        dto.setRecipientName(recipient.getFullName());
        dto.setProjectId(saved.getProjectId());
        dto.setContent(saved.getContent());
        dto.setTimestamp(saved.getTimestamp());
        dto.setRead(saved.isRead());

        // Project feed for both users viewing the project thread
        messagingTemplate.convertAndSend("/topic/project." + project.getId() + ".messages", dto);

        // Direct queues (receiver + sender)
        if (recipient.getEmail() != null) {
            messagingTemplate.convertAndSendToUser(recipient.getEmail(), "/queue/messages", dto);
        }
        if (sender.getEmail() != null) {
            messagingTemplate.convertAndSendToUser(sender.getEmail(), "/queue/messages", dto);
        }
    }

    //  TYPING INDICATOR (PRIVATE + PROJECT-SCOPED)
    @MessageMapping("/chat.typing")
    public void typing(ChatMessage msg) {
        // Keep typing as a lightweight project topic event
        messagingTemplate.convertAndSend(
                "/topic/project." + msg.getProjectId() + ".typing",
                msg
        );
    }
}
