package Tourmate.accompany.dto;

import Tourmate.accompany.domain.ChatMessage;

import java.time.LocalDateTime;

public class ChatMessageResponse {
    private String sender;
    private String message;
    private LocalDateTime sentAt;

    public ChatMessageResponse(ChatMessage message) {
        this.sender = message.getSender();
        this.message = message.getMessage();
        this.sentAt = message.getSentAt();
    }
}
