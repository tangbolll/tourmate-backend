package Tourmate.accompany.dto;

import Tourmate.accompany.domain.ChatRoom;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Getter
public class ChatRoomResponse {
    private Long id;
    private String roomName;
    private LocalDateTime createdAt;
    private boolean active;
    private List<UserResponse> participants;

    public ChatRoomResponse(ChatRoom chatRoom){
        this.roomName= chatRoom.getRoomName();
        this.id = chatRoom.getId();
        this.createdAt = LocalDateTime.now();
        this.active = chatRoom.isActive();
        // Lazy 강제 초기화
        if (chatRoom.getUsers() != null) {
            chatRoom.getUsers().size(); // 강제 초기화
            this.participants = chatRoom.getUsers().stream()
                    .map(UserResponse::new)
                    .collect(Collectors.toList());
        }
    }
}
