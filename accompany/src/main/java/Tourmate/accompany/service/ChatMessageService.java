package Tourmate.accompany.service;

import Tourmate.accompany.domain.ChatMessage;
import Tourmate.accompany.dto.ChatMessageRequest;
import Tourmate.accompany.dto.ChatMessageResponse;
import Tourmate.accompany.repository.ChatMessageRepository;
import Tourmate.accompany.repository.ChatRoomRepository;
import Tourmate.accompany.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;
    private final ChatRoomRepository chatRoomRepository;
    private final UserRepository userRepository;

    public ChatMessageService(ChatMessageRepository chatMessageRepository, ChatRoomRepository chatRoomRepository, UserRepository userRepository) {
        this.chatMessageRepository = chatMessageRepository;
        this.chatRoomRepository = chatRoomRepository;
        this.userRepository = userRepository;
    }
    public List<ChatMessage> getAllChatMessages(){
        return chatMessageRepository.findAll();
    }

    public ChatMessage save(ChatMessage chatMessage) {
        return chatMessageRepository.save(chatMessage);
    }

    public void sendMessage(Long roomId, ChatMessageRequest request) {
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setChatRoom(chatRoomRepository.findById(roomId).orElse(null));
        chatMessage.setSender(userRepository.findById(request.getSenderId()).orElse(null));
        chatMessage.setContent(request.getMessage());
        chatMessage.setSendTime(LocalDateTime.now()); 
        

        // 추가하는게 맞는건가?
        // chatMessage.setId(request.getId());

        save(chatMessage);
        return;
    }
}
