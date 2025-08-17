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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime; 
import java.util.ArrayList;  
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

    // 🔧 통합된 메서드 - 조회 또는 생성 (중복 방지)
    @Transactional
    public ChatRoomResponse getOrCreateChatRoomByAccompanyId(Long accompanyId) {
        try {
            System.out.println("채팅방 조회/생성 시도: accompanyId=" + accompanyId);
            
            // 1. 동행 정보 확인
            Accompany accompany = accompanyRepository.findById(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("동행이 존재하지 않습니다: " + accompanyId));
            
            // 2. 기존 채팅방 확인
            ChatRoom existingChatRoom = accompany.getChatRoom();
            if (existingChatRoom != null) {
                System.out.println("✅ 기존 채팅방 반환: roomId=" + existingChatRoom.getId());
                return new ChatRoomResponse(existingChatRoom);
            }
            
            // 3. 새 채팅방 생성
            System.out.println("📝 새 채팅방 생성 시작: accompanyId=" + accompanyId);
            return createChatRoomForAccompany(accompanyId);
            
        } catch (DataIntegrityViolationException e) {
            // 4. 동시 생성 시 재조회
            System.out.println("🔄 동시 생성 감지, 재조회: accompanyId=" + accompanyId);
            Accompany accompany = accompanyRepository.findById(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("동행이 존재하지 않습니다: " + accompanyId));
            
            ChatRoom concurrentRoom = accompany.getChatRoom();
            if (concurrentRoom != null) {
                return new ChatRoomResponse(concurrentRoom);
            } else {
                throw new RuntimeException("채팅방 생성 실패: " + accompanyId);
            }
        }
    }

    // 🔧 수정된 메시지 조회 (안전한 버전)
    public List<ChatMessageResponse> getMessages(Long roomId) {
        ChatRoom chatRoom = chatRoomRepository.findById(roomId)
            .orElseThrow(() -> new IllegalArgumentException("채팅방이 존재하지 않습니다: " + roomId));
        
        List<ChatMessage> chatMessages = chatRoom.getMessages();
        return chatMessages.stream()
            .map(ChatMessageResponse::new)
            .collect(Collectors.toList());
    }

    // 🔧 개선된 채팅방 생성 (양방향 관계 설정)
    @Transactional
    public ChatRoomResponse createChatRoomForAccompany(Long accompanyId) {
        try {
            System.out.println("새 채팅방 생성 시작: accompanyId=" + accompanyId);
            
            // 1. 동행 정보 가져오기
            Accompany accompany = accompanyRepository.findById(accompanyId)
                    .orElseThrow(() -> new IllegalArgumentException("동행이 존재하지 않습니다: " + accompanyId));

            // 2. 이미 채팅방이 있는지 다시 확인 (동시성 방지)
            if (accompany.getChatRoom() != null) {
                System.out.println("✅ 이미 채팅방이 존재함: roomId=" + accompany.getChatRoom().getId());
                return new ChatRoomResponse(accompany.getChatRoom());
            }

            // 3. 새 채팅방 생성
            ChatRoom chatRoom = new ChatRoom();
            chatRoom.setRoomName(accompany.getTitle() + " 채팅방");
            chatRoom.setActive(true);
            chatRoom.setCreatedAt(LocalDateTime.now());
            chatRoom.setAccompany(accompany); // 🔧 양방향 관계 설정

            // 4. 채팅방 저장
            ChatRoom savedChatRoom = chatRoomRepository.save(chatRoom);

            // 5. 동행에 채팅방 연결
            accompany.setChatRoom(savedChatRoom);
            accompanyRepository.save(accompany);

            System.out.println("✅ 새 채팅방 생성 완료: roomId=" + savedChatRoom.getId());

            return new ChatRoomResponse(savedChatRoom);

        } catch (Exception e) {
            System.err.println("❌ 채팅방 생성 실패: " + e.getMessage());
            throw new RuntimeException("채팅방 생성에 실패했습니다: " + e.getMessage(), e);
        }
    }

    // 🔧 유지 (수정 없음)
    @Transactional
    public void exitChatRoom(Long chatRoomId, Long userId) {
        ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
                .orElseThrow(() -> new IllegalArgumentException("ChatRoom not found with ID: " + chatRoomId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        if (!user.getChatRoomList().contains(chatRoom)) {
            throw new IllegalStateException("User is not a participant in this chatroom.");
        }

        user.getChatRoomList().remove(chatRoom);
        userRepository.save(user);

        chatRoom.getUsers().remove(user);
        chatRoomRepository.save(chatRoom);
    }

    // 🗑️ 삭제된 메서드들 (위험하므로 제거)
    // - getChatRoomByAccompanyId() → getOrCreateChatRoomByAccompanyId()로 대체
}