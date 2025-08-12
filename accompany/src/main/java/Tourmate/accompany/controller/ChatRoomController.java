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
    public ChatRoomResponse getChatRoom(@PathVariable("postId") Long accompanyId) {
        try {
            // 먼저 기존 채팅방 찾기
            return chatRoomService.getChatRoomByAccompanyId(accompanyId);
        } catch (Exception e) {
            // 없으면 자동 생성
            System.out.println("채팅방이 없어서 새로 생성합니다: " + accompanyId);
            return chatRoomService.createChatRoomForAccompany(accompanyId);
        }
    }

    // 이전 메시지 조회 (초기 로딩용)
    @GetMapping("/chatroom/{roomId}/messages")
    public List<ChatMessageResponse> getMessages(@PathVariable Long roomId) {
        return chatRoomService.getMessages(roomId);
    }

    // 내가 속한 채팅방
    @GetMapping("/my-chatrooms")
    public List<ChatRoom> getMyChatRooms(@RequestParam Long id) {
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
