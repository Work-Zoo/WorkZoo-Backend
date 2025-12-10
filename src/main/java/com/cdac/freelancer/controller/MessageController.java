package com.cdac.freelancer.controller;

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
import org.springframework.data.mongodb.repository.MongoRepository;


import java.util.List;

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

        public String getRecipientId() {
            return recipientId;
        }

        public String getProjectId() {
            return projectId;
        }

        public String getContent() {
            return content;
        }
    }

    @PostMapping
    public Message send(@AuthenticationPrincipal User sender,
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

        return messageRepository.save(msg);
    }

    @GetMapping("/unread")
    public List<Message> unread(@AuthenticationPrincipal User user) {
        return messageRepository.findByRecipientIdAndReadIsFalse(user.getId());
    }

    @GetMapping("/conversation")
    public List<Message> getConversation(
            @AuthenticationPrincipal User user,
            @RequestParam String projectId,
            @RequestParam String otherUser
    ) {
        return messageRepository.getConversation(projectId, user.getId(), otherUser);
    }


}
