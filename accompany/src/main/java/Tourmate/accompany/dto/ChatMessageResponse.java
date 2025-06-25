package Tourmate.accompany.dto;

import Tourmate.accompany.domain.ChatMessage;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ChatMessageResponse {
    private Long roomId;
    private Long senderId;
    private String senderNickname;
    private String content;
    private LocalDateTime sendTime;

    public ChatMessageResponse(ChatMessage message) {
        this.roomId = message.getChatRoom().getId();
        this.senderId = message.getSender().getUserId();
        this.senderNickname = message.getSender().getNickname();
        this.content = message.getContent();
        this.sendTime = message.getSendTime();
    }
}
