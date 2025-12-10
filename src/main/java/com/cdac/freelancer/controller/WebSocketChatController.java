package com.cdac.freelancer.controller;

import com.cdac.freelancer.model.Message;
import com.cdac.freelancer.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class WebSocketChatController {

    private final MessageRepository messageRepository;

    @MessageMapping("/sendMessage")
    @SendTo("/topic/chat")
    public Message sendMessage(Message message) {
        message.setTimestamp(System.currentTimeMillis());
        messageRepository.save(message);
        return message;
    }

    @MessageMapping("/typing")
    @SendTo("/topic/typing")
    public String typing(String payload) {
        return payload;  // returns: "{senderId:..., projectId:...}"
    }
}
