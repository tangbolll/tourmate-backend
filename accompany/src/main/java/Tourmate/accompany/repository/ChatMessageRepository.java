package Tourmate.accompany.repository;

import Tourmate.accompany.domain.ChatMessage;

import java.util.List;

public interface ChatMessageRepository {
    ChatMessage save(ChatMessage message); // 메시지 저장
    List<ChatMessage> findByChatRoomId(Long chatRoomId); // 특정 채팅방 메시지 목록
    List<ChatMessage> findRecentMessages(Long chatRoomId, int limit); // 최근 메시지 몇 개
    void delete(ChatMessage message); // 메시지 삭제 (선택사항)
}
