package Tourmate.accompany.service;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.ChatMessage;
import Tourmate.accompany.domain.ChatRoom;
import Tourmate.accompany.dto.ChatMessageRequest;
import Tourmate.accompany.dto.ChatMessageResponse;
import Tourmate.accompany.dto.ChatRoomResponse;
import Tourmate.accompany.repository.AccompanyRepository;
import Tourmate.accompany.repository.ChatRoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChatRoomService {
    private final ChatRoomRepository chatRoomRepository;
    private final AccompanyRepository accompanyRepository;

    public ChatRoomService(ChatRoomRepository chatRoomRepository, AccompanyRepository accompanyRepository) {
        this.chatRoomRepository = chatRoomRepository;
        this.accompanyRepository = accompanyRepository;
    }
    public List<ChatRoom> getAllChatRooms(){
        return chatRoomRepository.findAll();
    }

    public ChatRoom save(ChatRoom chatRoom) {
        return chatRoomRepository.save(chatRoom);
    }

    public ChatRoomResponse getChatRoomByAccompanyId(Long accompanyId) {
        Accompany accompany = accompanyRepository.findById(accompanyId).orElse(null);
        ChatRoom chatRoom = accompany.getChatRoom();
        return new ChatRoomResponse(chatRoom);
    }

    public List<ChatMessageResponse> getMessages(Long roomId) {
        ChatRoom chatRoom = chatRoomRepository.findById(roomId).orElse(null);
        List<ChatMessage> chatMessages = chatRoom.getMessages();
        return chatMessages.stream().map(ChatMessageResponse::new).collect(Collectors.toList());
    }
}
