package Tourmate.accompany.controller;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.ChatRoom;
import Tourmate.accompany.dto.*;
import Tourmate.accompany.service.AccompanyService;
import Tourmate.accompany.service.ChatMessageService;
import Tourmate.accompany.service.ChatRoomService;
import Tourmate.accompany.service.CommentService;
import Tourmate.accompany.service.UserService;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType; 

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/accompany")
public class AccompanyHomeController {

    private final AccompanyService accompanyService;
    private final ChatRoomService chatRoomService;
    private final ChatMessageService chatMessageService;
    private final UserService userService;
    private final CommentService commentService;

    // 생성자
    public AccompanyHomeController(AccompanyService accompanyService, ChatRoomService chatRoomService, ChatMessageService chatMessageService, UserService userService, CommentService commentService) {
        this.accompanyService = accompanyService;
        this.chatRoomService = chatRoomService;
        this.chatMessageService = chatMessageService;
        this.userService = userService;
        this.commentService = commentService;
    }

    // 동행 홈
    @GetMapping("/home")
    public AccompanyHomeResponse getHomeData(@RequestParam Long userId) {
        System.out.println("프론트엔드에서 요청이 들어왔습니다.");
        List<AccompanyDetailResponse> myAccompanies = accompanyService.findApplyingAccompanies(userId).stream()
                .map(AccompanyDetailResponse::new)
                .collect(Collectors.toList());
        List<AccompanyDetailResponse> feed = accompanyService.getAllAccompanies().stream()
                .map(AccompanyDetailResponse::new)
                .collect(Collectors.toList());
        System.out.println("요청 처리 완료");
        return new AccompanyHomeResponse(myAccompanies, feed);
    }
    // 내가 만든 동행 (예외처리 나중에)
    @GetMapping("/my/{userId}")
    public List<AccompanyDetailResponse> getMyCreatedAccompanies(@PathVariable Long userId) { // 반환 타입을 DTO 리스트로 변경
        System.out.println("프론트엔드에서 내가 만든 동행 요청이 들어왔습니다. User ID: " + userId);
        List<AccompanyDetailResponse> myAccompanies = accompanyService.findMyCreatedAccompanies(userId); // 수정된 서비스 메서드 호출
        System.out.println("내가 만든 동행 요청 처리 완료");
        return myAccompanies;
    }

    // 동행 상세
    @GetMapping("/AccompanyPost")
    public ResponseEntity<AccompanyDetailResponse> getAccompanyDetailByQuery(@RequestParam Long postId) {
        System.out.println("상세 동행 요청 (쿼리): " + postId);
        return accompanyService.getAccompanyById(postId)
                .map(AccompanyDetailResponse::new)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    public Optional<Accompany> getAccompanyDetailByQuery(
        @RequestParam Long postId,
        HttpServletRequest request) {

        System.out.println("상세 동행 요청 (쿼리): " + postId);

        Optional<Accompany> accompany = accompanyService.getAccompanyById(postId);

        if (accompany.isPresent()) {
            String baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
            System.out.println("🌐 Base URL: " + baseUrl);

            Set<String> originalUrls = accompany.get().getImageUrls();
            System.out.println("📷 원본 URLs: " + originalUrls);

            Set<String> updatedImageUrls = originalUrls.stream()
                .map(url -> {
                    String result = url.startsWith("http") ? url : baseUrl + url;
                    System.out.println("🔄 변환: " + url + " → " + result);
                    return result;
                })
                .collect(Collectors.toSet());

            accompany.get().setImageUrls(updatedImageUrls);
            System.out.println("✅ 최종 URLs: " + updatedImageUrls);
        }

        return accompany;
    }

    @PostMapping(value = "/create", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Accompany createAccompany(@ModelAttribute AccompanyCreateRequest request) {
        // 원래 로직 그대로 사용
        Accompany newaccompany = accompanyService.createAccompany(request);
        return newaccompany;
    }
    // 동행 마감

//     // 동행 채팅룸
//     @GetMapping("/{accompanyId}/chatroom")
//     public ChatRoomResponse getChatRoom(@PathVariable Long accompanyId) {
//         return chatRoomService.getChatRoomByAccompanyId(accompanyId);
//     }

    // 동행 ID 기준 채팅방 조회 (postId → accompanyId로 명시적 매핑)
    // 기존 getChatRoom 메서드를 수정해서 없으면 자동 생성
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

    // 메시지 전송
    @PostMapping("/chatroom/{roomId}/message")
    public void sendMessage(@PathVariable Long roomId, @RequestBody ChatMessageRequest request) {
        chatMessageService.sendMessage(roomId, request);
    }
    // 메시지 조회
    @GetMapping("/chatroom/{roomId}/messages")
    public List<ChatMessageResponse> getMessages(@PathVariable Long roomId) {
        return chatRoomService.getMessages(roomId);
    }
    // 내가 속한 채팅방
    @GetMapping("/my-chatrooms")
    public List<ChatRoom> getMyChatRooms(@RequestParam Long userId) {
        return userService.getChatRoomsForUser(userId);
    }

    // 좋아요 추가/취소
    @PostMapping("/{accompanyId}/like")
    public ResponseEntity<AccompanyLikeResponse> toggleLike(@PathVariable Long accompanyId, @RequestParam Long userId) {
        boolean isLiked = accompanyService.toggleLike(accompanyId, userId);
        int likeCount = accompanyService.getLikeCount(accompanyId);
        return ResponseEntity.ok(new AccompanyLikeResponse(isLiked, likeCount));
    }

    // 좋아요 상태 조회 (선택 사항, 필요시 추가)
    @GetMapping("/{accompanyId}/like/status")
    public ResponseEntity<AccompanyLikeResponse> getLikeStatus(@PathVariable Long accompanyId, @RequestParam Long userId) {
        boolean isLiked = accompanyService.isAccompanyLikedByUser(accompanyId, userId);
        int likeCount = accompanyService.getLikeCount(accompanyId);
        return ResponseEntity.ok(new AccompanyLikeResponse(isLiked, likeCount));
    }

    // 댓글 작성
    @PostMapping("/{accompanyId}/comments")
    public ResponseEntity<CommentResponse> createComment(@PathVariable Long accompanyId, @RequestBody CommentCreateRequest request) {
        CommentResponse comment = commentService.createComment(accompanyId, request);
        return ResponseEntity.ok(comment);
    }

    // 댓글 조회
    @GetMapping("/{accompanyId}/comments")
    public ResponseEntity<List<CommentResponse>> getComments(@PathVariable Long accompanyId) {
        List<CommentResponse> comments = commentService.getCommentsByAccompanyId(accompanyId);
        return ResponseEntity.ok(comments);
    }
}