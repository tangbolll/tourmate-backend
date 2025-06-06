package Tourmate.accompany.dto;

import Tourmate.accompany.domain.ChatMessage;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ChatMessageRequest {
    private Long id;
    private Long senderId;
    private String message;
    private LocalDateTime sendTime;
    public ChatMessageRequest(ChatMessage chatMessage){
        this.sendTime = LocalDateTime.now();
    }
}
