package Tourmate.accompany.service;

import Tourmate.accompany.domain.ChatMessage;
import Tourmate.accompany.repository.ChatMessageRepository;
import Tourmate.accompany.repository.ChatRoomRepository;

import java.util.List;

public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;

    public ChatMessageService(ChatMessageRepository chatMessageRepository) {
        this.chatMessageRepository = chatMessageRepository;
    }
    public List<ChatMessage> getAllChatMessages(){
        return chatMessageRepository.findAll();
    }

    public ChatMessage save(ChatMessage chatMessage) {
        return chatMessageRepository.save(chatMessage);
    }
}
