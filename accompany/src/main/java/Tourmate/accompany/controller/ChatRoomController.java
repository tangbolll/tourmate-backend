package Tourmate.accompany.controller;

import Tourmate.accompany.domain.ChatRoom;
import Tourmate.accompany.dto.ChatMessageRequest;
import Tourmate.accompany.dto.ChatMessageResponse;
import Tourmate.accompany.dto.ChatRoomResponse;
import Tourmate.accompany.service.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/accompany")

public class ChatRoomController {
    private final ChatRoomService chatRoomService;
    private final ChatMessageService chatMessageService;
    private final UserService userService;

    // 생성자
    public ChatRoomController(AccompanyService accompanyService, ChatRoomService chatRoomService, ChatMessageService chatMessageService, UserService userService, CommentService commentService) {
        this.chatRoomService = chatRoomService;
        this.chatMessageService = chatMessageService;
        this.userService = userService;
    }

    // 동행 ID 기준 채팅방 조회 (postId → accompanyId로 명시적 매핑)
    @GetMapping("/{postId}/chatroom")
    public ResponseEntity<ChatRoomResponse> getChatRoom(@PathVariable("postId") Long accompanyId) {
        try {
            System.out.println("채팅방 조회/생성 요청: accompanyId=" + accompanyId);
            
            // 🔧 새로운 통합 메서드 사용
            ChatRoomResponse chatRoom = chatRoomService.getOrCreateChatRoomByAccompanyId(accompanyId);
            return ResponseEntity.ok(chatRoom);
            
        } catch (IllegalArgumentException e) {
            System.err.println("❌ 잘못된 요청: " + e.getMessage());
            return ResponseEntity.badRequest().build();
            
        } catch (Exception e) {
            System.err.println("❌ 서버 오류: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // 채팅리스트 -> 하나의 채팅룸으로 접근
    @GetMapping("/chatroom/{chatRoomId}")
    public ResponseEntity<ChatRoomResponse> getChatRoomById(@PathVariable Long chatRoomId) {
        try {
            System.out.println("채팅방 직접 조회 요청: chatRoomId=" + chatRoomId);
            
            ChatRoomResponse chatRoom = chatRoomService.getChatRoomById(chatRoomId);
            return ResponseEntity.ok(chatRoom);
            
        } catch (IllegalArgumentException e) {
            System.err.println("❌ 잘못된 요청: " + e.getMessage());
            return ResponseEntity.badRequest().build();
            
        } catch (Exception e) {
            System.err.println("❌ 서버 오류: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // 이전 메시지 조회 (초기 로딩용)
    @GetMapping("/chatroom/{roomId}/messages")
    public List<ChatMessageResponse> getMessages(@PathVariable Long roomId) {
        return chatRoomService.getMessages(roomId);
    }

    // 내가 속한 채팅방
    @GetMapping("/my-chatrooms")
    public List<ChatRoomResponse> getMyChatRooms(@RequestParam Long id) {
        return userService.getChatRoomsForUser(id);
    }


    @DeleteMapping("/chatroom/{chatRoomId}/exit")
    public ResponseEntity<String> exitChatRoom(@PathVariable Long chatRoomId, @RequestParam Long userId) {
        try {
            chatRoomService.exitChatRoom(chatRoomId, userId);
            return ResponseEntity.ok("Successfully exited the chatroom.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to exit chatroom: " + e.getMessage());
        }
    }
}
