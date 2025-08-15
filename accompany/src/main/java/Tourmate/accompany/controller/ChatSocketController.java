package Tourmate.accompany.controller;

import Tourmate.accompany.dto.ChatMessageRequest;
import Tourmate.accompany.dto.ChatMessageResponse;
import Tourmate.accompany.service.ChatMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class ChatSocketController {

    private final ChatMessageService chatMessageService;

    @Autowired
    public ChatSocketController(ChatMessageService chatMessageService) {
        this.chatMessageService = chatMessageService;
    }

    @MessageMapping("/chat.sendMessage")
    public void sendMessage(ChatMessageRequest request) {
        chatMessageService.sendMessage(request.getRoomId(), request);
    }
}

