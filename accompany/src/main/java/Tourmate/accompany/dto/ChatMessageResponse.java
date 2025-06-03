package Tourmate.accompany.dto;

import Tourmate.accompany.domain.ChatMessage;

import java.time.LocalDateTime;

public class ChatMessageResponse {
    private String content;
    private LocalDateTime sendTime;

    public ChatMessageResponse(ChatMessage message) {
        this.content = message.getContent();
        this.sendTime = message.getSendTime();
    }
}
