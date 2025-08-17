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
    private final SimpMessagingTemplate messagingTemplate;

    @Autowired
    public ChatSocketController(ChatMessageService chatMessageService, 
                               SimpMessagingTemplate messagingTemplate) {
        this.chatMessageService = chatMessageService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat.sendMessage")
    public void sendMessage(ChatMessageRequest request) {
            
            // 1. 메시지 저장 및 응답 받기
            ChatMessageResponse savedMessage = chatMessageService.sendMessage(request.getRoomId(), request);
            
            // 2. 해당 채팅방 구독자들에게 브로드캐스트
            messagingTemplate.convertAndSend(
                "/topic/chatroom." + request.getRoomId(), 
                savedMessage
            );
    }
}