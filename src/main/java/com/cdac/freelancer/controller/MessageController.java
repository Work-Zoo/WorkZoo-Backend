package com.cdac.freelancer.controller;

import com.cdac.freelancer.dto.message.MessageResponse;
import com.cdac.freelancer.exception.ResourceNotFoundException;
import com.cdac.freelancer.model.Message;
import com.cdac.freelancer.model.Project;
import com.cdac.freelancer.model.User;
import com.cdac.freelancer.repository.MessageRepository;
import com.cdac.freelancer.repository.ProjectRepository;
import com.cdac.freelancer.repository.UserRepository;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;

    public MessageController(MessageRepository messageRepository,
                             UserRepository userRepository,
                             ProjectRepository projectRepository) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
    }

    public static class SendMessageRequest {
        @NotNull
        public String recipientId;
        @NotNull
        public String projectId;
        @NotBlank
        public String content;

        public String getRecipientId() { return recipientId; }
        public String getProjectId() { return projectId; }
        public String getContent() { return content; }
    }

    @GetMapping("/threads")
    public List<MessageResponse> getThreads(@AuthenticationPrincipal User user) {

        List<Message> messages = messageRepository.findAllByUser(user.getId());

        return messages.stream().map(msg -> {
            User sender = userRepository.findById(msg.getSenderId()).orElse(null);
            User recipient = userRepository.findById(msg.getRecipientId()).orElse(null);
            return mapToDto(msg, sender, recipient);
        }).collect(Collectors.toList());
    }


    //  SEND MESSAGE (RETURNS NAMES)
    @PostMapping
    public MessageResponse send(@AuthenticationPrincipal User sender,
                                @RequestBody SendMessageRequest req) {

        User recipient = userRepository.findById(req.getRecipientId())
                .orElseThrow(() -> new ResourceNotFoundException("Recipient not found"));

        Project project = projectRepository.findById(req.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));

        Message msg = new Message();
        msg.setSenderId(sender.getId());
        msg.setRecipientId(recipient.getId());
        msg.setProjectId(project.getId());
        msg.setContent(req.getContent());
        msg.setTimestamp(LocalDateTime.now());
        msg.setRead(false);

        Message saved = messageRepository.save(msg);

        return mapToDto(saved, sender, recipient);
    }

    //  UNREAD MESSAGES WITH NAMES
    @GetMapping("/unread")
    public List<MessageResponse> unread(@AuthenticationPrincipal User user) {

        return messageRepository.findByRecipientIdAndReadIsFalse(user.getId())
                .stream()
                .map(msg -> {
                    User sender = userRepository.findById(msg.getSenderId()).orElse(null);
                    User recipient = userRepository.findById(msg.getRecipientId()).orElse(null);
                    return mapToDto(msg, sender, recipient);
                })
                .collect(Collectors.toList());
    }

    //  FULL CONVERSATION WITH NAMES

    @GetMapping("/conversation")
    public List<Message> conversation(@AuthenticationPrincipal User user,
                                      @RequestParam String projectId,
                                      @RequestParam String peerId) {
        // Two-way conversation between current user and peer for one project
        return messageRepository
                .findByProjectIdAndParticipants(projectId, user.getId(), peerId);
    }


    //  DTO MAPPER
    private MessageResponse mapToDto(Message msg, User sender, User recipient) {

        MessageResponse res = new MessageResponse();

        res.setId(msg.getId());
        res.setSenderId(msg.getSenderId());
        res.setSenderName(sender != null ? sender.getFullName() : "Unknown");

        res.setRecipientId(msg.getRecipientId());
        res.setRecipientName(recipient != null ? recipient.getFullName() : "Unknown");

        res.setProjectId(msg.getProjectId());
        res.setContent(msg.getContent());
        res.setTimestamp(msg.getTimestamp());
        res.setRead(msg.isRead());

        return res;
    }
}
