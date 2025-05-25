package Tourmate.accompany.repository;

import Tourmate.accompany.domain.ChatMessage;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class MemoryChatMessageRepository implements ChatMessageRepository {
    private final Map<Long, ChatMessage> store = new HashMap<>();
    private long sequence = 0L;

    @Override
    public ChatMessage save(ChatMessage message) {
        message.setId(++sequence);
        store.put(message.getId(), message);
        return message;
    }

    @Override
    public List<ChatMessage> findByChatRoomId(Long chatRoomId) {
        return store.values().stream()
                .filter(msg -> msg.getChatRoom().getId().equals(chatRoomId))
                .sorted(Comparator.comparing(ChatMessage::getSentAt))
                .collect(Collectors.toList());
    }

    @Override
    public List<ChatMessage> findRecentMessages(Long chatRoomId, int limit) {
        return store.values().stream()
                .filter(msg -> msg.getChatRoom().getId().equals(chatRoomId))
                .sorted(Comparator.comparing(ChatMessage::getSentAt).reversed())
                .limit(limit)
                .sorted(Comparator.comparing(ChatMessage::getSentAt)) // 시간 순으로 정렬
                .collect(Collectors.toList());
    }

    @Override
    public void delete(ChatMessage message) {
        store.remove(message.getId());
    }
}
