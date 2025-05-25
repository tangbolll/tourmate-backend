package Tourmate.accompany.service;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.ChatRoom;
import Tourmate.accompany.dto.ChatRoomResponse;
import Tourmate.accompany.repository.AccompanyRepository;
import Tourmate.accompany.repository.ChatRoomRepository;

public class ChatRoomService {
    private final ChatRoomRepository chatRoomRepository;
    private final AccompanyRepository accompanyRepository;
    public ChatRoomService(ChatRoomRepository chatRoomRepository,
                               AccompanyRepository accompanyRepository) {
        this.chatRoomRepository = chatRoomRepository;
        this.accompanyRepository = accompanyRepository;
    }


}
