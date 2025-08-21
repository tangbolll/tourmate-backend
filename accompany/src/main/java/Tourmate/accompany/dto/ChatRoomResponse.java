package Tourmate.accompany.dto;

import Tourmate.accompany.domain.ChatMessage;
import Tourmate.accompany.domain.ChatRoom;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Getter
public class ChatRoomResponse {
    private Long id;
    private String roomName;
    private LocalDateTime createdAt;
    private boolean active;
    private List<UserResponse> participants;
    private String latestMessage;
    private Long accompanyId;

    public ChatRoomResponse(ChatRoom chatRoom){
        this.roomName= chatRoom.getRoomName();
        this.id = chatRoom.getId();
        this.createdAt = LocalDateTime.now();
        this.accompanyId = chatRoom.getAccompany().getId();
        this.active = chatRoom.isActive();
        // Lazy 강제 초기화
        if (chatRoom.getUsers() != null) {
            chatRoom.getUsers().size(); // 강제 초기화
            this.participants = chatRoom.getUsers().stream()
                    .map(UserResponse::new)
                    .collect(Collectors.toList());
        }

        if (chatRoom.getMessages() != null && !chatRoom.getMessages().isEmpty()) {
            chatRoom.getMessages().size(); // Lazy 강제 초기화
            ChatMessage lastMessage = chatRoom.getMessages().stream()
                    .max(Comparator.comparing(ChatMessage::getSendTime))
                    .orElse(null);

            if (lastMessage != null) {
                this.latestMessage = lastMessage.getContent();
            }
        } else {
            this.latestMessage = ""; // 메시지가 없으면 빈 문자열 처리
        }

    }
}
