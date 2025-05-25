package Tourmate.accompany.repository;

import Tourmate.accompany.domain.ChatRoom;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

public class MemoryChatRoomRepository implements ChatRoomRepository {

    private Map<Long, ChatRoom> store = new HashMap<>();
    private long sequence = 0L;

    @Override
    public ChatRoom save(ChatRoom chatRoom) {
        chatRoom.setId(++sequence);
        store.put(chatRoom.getId(), chatRoom);
        return chatRoom;
    }

    @Override
    public Optional<ChatRoom> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public ChatRoom close(Long id) {
        ChatRoom chatRoom = store.get(id);
        if (chatRoom == null) {
            throw new NoSuchElementException("ChatRoom not found with id: " + id);
        }

        chatRoom.updateActiveStatus();  // 상태 업데이트

        if (!chatRoom.isActive()) {
            throw new IllegalStateException("ChatRoom is already inactive: " + id);
        }

        chatRoom.setActive(false); // 이건 "관리자가 수동으로" 종료할 경우만 필요

        return chatRoom;
    }
}