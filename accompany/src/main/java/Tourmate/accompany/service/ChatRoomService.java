package Tourmate.accompany.service;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.ChatMessage;
import Tourmate.accompany.domain.ChatRoom;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.ChatMessageRequest;
import Tourmate.accompany.dto.ChatMessageResponse;
import Tourmate.accompany.dto.ChatRoomResponse;
import Tourmate.accompany.repository.AccompanyRepository;
import Tourmate.accompany.repository.ChatRoomRepository;
import Tourmate.accompany.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;  // 🎯 추가
import java.util.ArrayList;     // 🎯 추가
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ChatRoomService {
    private final ChatRoomRepository chatRoomRepository;
    private final AccompanyRepository accompanyRepository;
    private final UserRepository userRepository;

    public ChatRoomService(ChatRoomRepository chatRoomRepository, AccompanyRepository accompanyRepository, UserRepository userRepository) {
        this.chatRoomRepository = chatRoomRepository;
        this.accompanyRepository = accompanyRepository;
        this.userRepository = userRepository;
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

    // 🎯 새로 추가하는 메서드
    public ChatRoomResponse createChatRoomForAccompany(Long accompanyId) {
        try {
            System.out.println("새 채팅방 생성 시작: accompanyId=" + accompanyId);
            
            // 1. 동행 정보 가져오기
            Accompany accompany = accompanyRepository.findById(accompanyId)
                    .orElseThrow(() -> new IllegalArgumentException("동행이 존재하지 않습니다."));

            // 2. 새 채팅방 생성
            ChatRoom chatRoom = new ChatRoom();
            chatRoom.setRoomName(accompany.getTitle() + " 채팅방");
            chatRoom.setActive(true);
            chatRoom.setCreatedAt(LocalDateTime.now());

            // 3. 채팅방 저장
            ChatRoom savedChatRoom = chatRoomRepository.save(chatRoom);

            // 4. 동행에 채팅방 연결
            accompany.setChatRoom(savedChatRoom);
            accompanyRepository.save(accompany);

            System.out.println("✅ 새 채팅방 생성 완료: roomId=" + savedChatRoom.getId());

            // 5. 응답 생성
            return new ChatRoomResponse(savedChatRoom);

        } catch (Exception e) {
            System.err.println("❌ 채팅방 생성 실패: " + e.getMessage());
            throw new RuntimeException("채팅방 생성에 실패했습니다: " + e.getMessage());
        }
    }

    @Transactional
    public void exitChatRoom(Long chatRoomId, Long userId) {
        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> new IllegalArgumentException("ChatRoom not found with ID: " + chatRoomId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        // Check if the user is actually a participant in the chatroom
        if (!user.getChatRoomList().contains(chatRoom)) {
            throw new IllegalStateException("User is not a participant in this chatroom.");
        }

        // Remove the chatroom from the user's list of chatrooms
        // Since User is the owning side of the ManyToMany relationship, this is where the removal should happen.
        user.getChatRoomList().remove(chatRoom);
        userRepository.save(user); // Save the user to persist the change

        // Optionally, you might want to remove the user from the chatroom's list as well for consistency
        // although JPA manages the owning side. This might be useful for in-memory object state.
        chatRoom.getUsers().remove(user);
        chatRoomRepository.save(chatRoom);
    }
}