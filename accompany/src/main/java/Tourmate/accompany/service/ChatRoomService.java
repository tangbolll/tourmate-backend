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
import java.util.Set;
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
        // 1. 동행 정보를 먼저 조회합니다.
        Accompany accompany = accompanyRepository.findById(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("동행이 존재하지 않습니다: " + accompanyId));

        // 2. 기존 채팅방이 있다면 즉시 반환합니다. (가장 빠른 경로)
        if (accompany.getChatRoom() != null) {
            System.out.println("✅ 기존 채팅방 즉시 반환: roomId=" + accompany.getChatRoom().getId());
            return new ChatRoomResponse(accompany.getChatRoom());
        }

        // 3. 채팅방 생성을 시도합니다. 동시성 문제를 고려하여 try-catch로 감쌉니다.
        try {
            System.out.println("📝 새 채팅방 생성 시작: accompanyId=" + accompanyId);

            // 3-1. 새 ChatRoom 객체를 생성하고 기본 정보를 설정합니다.
            ChatRoom newChatRoom = new ChatRoom();
            newChatRoom.setAccompany(accompany);
            newChatRoom.setRoomName(accompany.getTitle() + " 채팅방");
            newChatRoom.setCreatedAt(LocalDateTime.now());

            // 3-2. ★가장 중요★ 참가자를 넣기 전에 ChatRoom을 먼저 저장해서 ID를 부여받습니다!
            ChatRoom savedChatRoom = chatRoomRepository.save(newChatRoom);

            // 3-3. 동행의 모든 참가자를 가져와 ID가 부여된 채팅방에 추가합니다.
            Set<User> participants = accompany.getParticipants();

            for (User participant : participants) {
                User managedUser = userRepository.findById(participant.getUserId())
                        .orElseThrow(() -> new IllegalArgumentException("User not found: " + participant.getUserId()));

                savedChatRoom.addUser(managedUser); // addUser 안에서 양방향 처리
            }
            System.out.println("참가자 수: " + savedChatRoom.getUsers().size());

            chatRoomRepository.save(savedChatRoom);
            chatRoomRepository.flush();

            System.out.println("🎉 새 채팅방 생성 완료: roomId=" + savedChatRoom.getId());
            return new ChatRoomResponse(savedChatRoom);

        } catch (DataIntegrityViolationException e) {
            // 4. 거의 동시에 다른 요청이 채팅방을 먼저 생성한 경우 (Unique Constraint 위반)
            // DB에서 다시 동행 정보를 조회하여 이미 생성된 채팅방을 안전하게 반환합니다.
            System.out.println("🔄 동시 생성 감지, 재조회: accompanyId=" + accompanyId);
            Accompany updatedAccompany = accompanyRepository.findById(accompanyId).get(); // .get()으로 처리, 이미 검증됨
            return new ChatRoomResponse(updatedAccompany.getChatRoom());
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

        if (!user.getChatRooms().contains(chatRoom)) {
            throw new IllegalStateException("User is not a participant in this chatroom.");
        }

        user.getChatRooms().remove(chatRoom);
        userRepository.save(user);

        chatRoom.getUsers().remove(user);
        chatRoomRepository.save(chatRoom);
    }

    public ChatRoomResponse getChatRoomById(Long chatRoomId) {
    ChatRoom chatRoom = chatRoomRepository.findById(chatRoomId)
        .orElseThrow(() -> new IllegalArgumentException("채팅방을 찾을 수 없습니다: " + chatRoomId));
    
    if (!chatRoom.isActive()) {
        throw new IllegalStateException("비활성화된 채팅방입니다.");
    }
    
    return new ChatRoomResponse(chatRoom);
    }

}