package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ChatRoomWithMessagesResponse {
    private ChatRoomResponse chatRoom;
    private List<ChatMessageResponse> messages;

    public ChatRoomWithMessagesResponse(ChatRoomResponse chatRoom, List<ChatMessageResponse> messages) {
        this.chatRoom = chatRoom;
        this.messages = messages;
    }
}
