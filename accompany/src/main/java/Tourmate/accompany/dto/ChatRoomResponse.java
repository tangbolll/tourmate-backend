package Tourmate.accompany.dto;

import Tourmate.accompany.domain.ChatRoom;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ChatRoomResponse {
    private Long id;
    private String roomName;
    private LocalDateTime createdAt;
    private boolean active;

    public ChatRoomResponse(ChatRoom chatRoom){
        this.roomName= chatRoom.getRoomName();
        this.id = chatRoom.getId();
        this.createdAt = LocalDateTime.now();
        this.active = chatRoom.isActive();
    }
}
