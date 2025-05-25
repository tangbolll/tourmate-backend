package Tourmate.accompany.repository;

import Tourmate.accompany.domain.ChatRoom;

import java.util.Optional;

public interface ChatRoomRepository {
    ChatRoom save(ChatRoom chatRoom);
    Optional<ChatRoom> findById(Long id);
    ChatRoom close(Long id);
}

