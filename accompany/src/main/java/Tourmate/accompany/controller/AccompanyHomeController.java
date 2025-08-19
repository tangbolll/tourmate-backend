package Tourmate.accompany.controller;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.ChatRoom;
import Tourmate.accompany.domain.TravelSchedule;
import Tourmate.accompany.dto.AccompanyCreateRequest;
import Tourmate.accompany.dto.AccompanyDetailResponse;
import Tourmate.accompany.dto.AccompanyHomeResponse;
import Tourmate.accompany.dto.AccompanyLikeResponse;
import Tourmate.accompany.dto.ChatMessageRequest;
import Tourmate.accompany.dto.ChatMessageResponse;
import Tourmate.accompany.dto.ChatRoomResponse;
import Tourmate.accompany.dto.CommentCreateRequest;
import Tourmate.accompany.dto.CommentResponse;
import Tourmate.accompany.dto.MyTourBriefResponse;
import Tourmate.accompany.dto.PostcardResponse;
import Tourmate.accompany.dto.PostcardSimpleResponse;
import Tourmate.accompany.dto.PostcardReportRequest;
import Tourmate.accompany.dto.ScheduleDetailResponse;
import Tourmate.accompany.service.AccompanyService;
import Tourmate.accompany.service.ChatMessageService;
import Tourmate.accompany.service.ChatRoomService;
import Tourmate.accompany.service.CommentService;
import Tourmate.accompany.service.MyTourService;
import Tourmate.accompany.service.PostcardService;
import Tourmate.accompany.service.TravelScheduleService;
import Tourmate.accompany.service.UserService;
import Tourmate.accompany.domain.AccompanyStatus;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/accompany")
public class AccompanyHomeController {

    private final AccompanyService accompanyService;
    private final UserService userService;
    private final CommentService commentService;
    private final MyTourService myTourService;
    private final TravelScheduleService travelScheduleService;
    private final PostcardService postcardService;

    // 생성자
    public AccompanyHomeController(AccompanyService accompanyService, ChatRoomService chatRoomService, ChatMessageService chatMessageService, UserService userService, CommentService commentService, MyTourService myTourService, TravelScheduleService travelScheduleService, PostcardService postcardService) {
        this.accompanyService = accompanyService;
        this.userService = userService;
        this.commentService = commentService;
        this.myTourService = myTourService;
        this.travelScheduleService = travelScheduleService;
        this.postcardService = postcardService;
    }

    // 동행 홈
    @GetMapping("/home")
    public AccompanyHomeResponse getHomeData(@RequestParam Long id) {
        System.out.println("프론트엔드에서 요청이 들어왔습니다.");
        List<AccompanyDetailResponse> myAccompanies = accompanyService.findApplyingAccompanies(id).stream()
                .map(AccompanyDetailResponse::new)
                .collect(Collectors.toList());
        List<AccompanyDetailResponse> feed = accompanyService.getAllAccompanies().stream()
                .map(AccompanyDetailResponse::new)
                .collect(Collectors.toList());
        System.out.println("요청 처리 완료");
        return new AccompanyHomeResponse(myAccompanies, feed);
    }

    @GetMapping("/my-tours/brief")
    public List<MyTourBriefResponse> getMyToursBrief(@RequestParam Long userId) {
        return myTourService.getMyToursBrief(userId);
    }

    @GetMapping("/schedule-detail/{travelId}")
    public List<ScheduleDetailResponse> getScheduleDetail(@PathVariable Long travelId) {
        return travelScheduleService.getSchedulesByTravelId(travelId);
    }

    @GetMapping("/postcards/feed")
    public Page<PostcardSimpleResponse> getPostcardFeed(Pageable pageable) {
        return postcardService.getPostcardFeed(pageable);
    }

    @GetMapping("/postcards/{postcardId}")
    public PostcardResponse getPostcard(@PathVariable Long postcardId) {
        return postcardService.getPostcard(postcardId);
    }

    @PostMapping("/postcards/{postcardId}/report")
    public ResponseEntity<String> reportPostcard(@PathVariable Long postcardId, @RequestBody PostcardReportRequest request) {
        try {
            postcardService.reportPostcard(postcardId, request.getReason());
            return ResponseEntity.ok("엽서 신고가 성공적으로 접수되었습니다.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("엽서 신고 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
    // 내가 만든 동행 (예외처리 나중에)
    // @GetMapping("/my/{userId}")
    // public List<AccompanyDetailResponse> getMyCreatedAccompanies(@PathVariable Long userId) { // 반환 타입을 DTO 리스트로 변경
    //     System.out.println("프론트엔드에서 내가 만든 동행 요청이 들어왔습니다. User ID: " + userId);
    //     List<AccompanyDetailResponse> myAccompanies = accompanyService.findMyCreatedAccompanies(userId); // 수정된 서비스 메서드 호출
    //     System.out.println("내가 만든 동행 요청 처리 완료");
    //     return myAccompanies;
    // }
    @GetMapping("/my/{userId}")
    public List<AccompanyDetailResponse> getMyCreatedAccompanies(@PathVariable Long userId) {
        System.out.println("프론트엔드에서 내가 만든 동행 요청이 들어왔습니다. User ID: " + userId);

        // 🔥 최신순 정렬 추가
        List<AccompanyDetailResponse> myAccompanies = accompanyService.findMyCreatedAccompanies(userId)
                .stream()
                .sorted((a, b) -> {
                    // postDate 기준 최신순 정렬 (내림차순)
                    LocalDateTime dateA = a.getPostDate() != null ? a.getPostDate() : LocalDateTime.MIN;
                    LocalDateTime dateB = b.getPostDate() != null ? b.getPostDate() : LocalDateTime.MIN;
                    return dateB.compareTo(dateA);
                })
                .collect(Collectors.toList());

        System.out.println("내가 만든 동행 요청 처리 완료 (최신순 정렬)");
        return myAccompanies;
    }

    // 동행 상세
    @GetMapping("/AccompanyPost")
    public ResponseEntity<AccompanyDetailResponse> getAccompanyDetail(
            @RequestParam Long postId, 
            @RequestParam(required = false) Long userId) {
        try {
            Optional<Accompany> accompanyOpt = accompanyService.getAccompanyById(postId);
            if (accompanyOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Accompany accompany = accompanyOpt.get();
            
            // 🔥 my-applications와 동일한 방식으로 DTO 생성
            AccompanyDetailResponse response = new AccompanyDetailResponse(accompany);
            
            // 🔥 실제 DB에서 사용자 신청 상태 조회 (my-applications와 동일한 로직)
            if (userId != null) {
                List<AccompanyDetailResponse> userApplications = accompanyService.findAppliedAccompanies(userId);
                AccompanyDetailResponse userApplication = userApplications.stream()
                    .filter(app -> app.getId().equals(postId))
                    .findFirst()
                    .orElse(null);
                
                if (userApplication != null) {
                    response.setUserApplicationStatus(userApplication.getUserApplicationStatus());
                    System.out.println(" my-applications 방식으로 찾은 상태: " + userApplication.getUserApplicationStatus());
                } else {
                    response.setUserApplicationStatus(null);
                    System.out.println(" 신청 내역 없음");
                }
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping(value = "/create")
    public ResponseEntity<?> createAccompany(
        @RequestPart(value = "request") AccompanyCreateRequest request,
        @RequestPart(value = "images", required = false) List<MultipartFile> images) { // <--- 이 부분 추가

        try {

            
            // 수정된 서비스 메서드 호출: request와 images를 모두 전달
            Accompany newAccompany = accompanyService.createAccompany(request, images);

            return ResponseEntity.ok().body(Map.of(
                "success", true,
                "message", "동행이 성공적으로 생성되었습니다.",
                "accompanyId", newAccompany.getId(),
                "title", newAccompany.getTitle()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", e.getMessage()
            ));
        }
    }

    // 좋아요 추가/취소
    @PostMapping("/{accompanyId}/like")
    public ResponseEntity<AccompanyLikeResponse> toggleLike(@PathVariable Long accompanyId, @RequestParam Long id) {
        boolean isLiked = accompanyService.toggleLike(accompanyId, id);
        int likeCount = accompanyService.getLikeCount(accompanyId);
        return ResponseEntity.ok(new AccompanyLikeResponse(isLiked, likeCount));
    }

    // 좋아요 상태 조회 (선택 사항, 필요시 추가)
    @GetMapping("/{accompanyId}/like/status")
    public ResponseEntity<AccompanyLikeResponse> getLikeStatus(@PathVariable Long accompanyId, @RequestParam Long id) {
        boolean isLiked = accompanyService.isAccompanyLikedByUser(accompanyId, id);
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

    // 동행 상태 조회 (신청한 동행 목록)
    @GetMapping("/my-applications")
    public ResponseEntity<List<AccompanyDetailResponse>> getMyApplications(@RequestParam Long id) {
        List<AccompanyDetailResponse> appliedAccompanies = accompanyService.findAppliedAccompanies(id);
        return ResponseEntity.ok(appliedAccompanies);
    }

    @GetMapping("/liked")
    public List<AccompanyDetailResponse> getLikedAccompanies(@RequestParam Long userId) {
        return accompanyService.getLikedAccompanies(userId);
    }

    // 동행 신청
    @PostMapping("/{accompanyId}/apply")
    public ResponseEntity<String> applyForAccompany(@PathVariable Long accompanyId, @RequestParam Long id) {
        try {
            accompanyService.applyForAccompany(accompanyId, id);
            return ResponseEntity.ok("Accompany application successful.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // 동행 신청 취소
    @PatchMapping("/{accompanyId}/apply/cancel")
    public ResponseEntity<String> cancelApplication(@PathVariable Long accompanyId, @RequestParam Long id) {
        try {
            accompanyService.cancelApplication(accompanyId, id);
            return ResponseEntity.ok("Accompany application cancelled.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // 동행 수락 (호스트)
    @PostMapping("/{accompanyId}/accept/{applicantId}")
    public ResponseEntity<String> acceptApplication(@PathVariable Long accompanyId, @PathVariable Long applicantId) {
        try {
            accompanyService.acceptApplication(accompanyId, applicantId);
            return ResponseEntity.ok("Accompany application accepted.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // 동행 거절 (호스트)
    @DeleteMapping("/{accompanyId}/reject/{applicantId}")
    public ResponseEntity<String> rejectApplication(@PathVariable Long accompanyId, @PathVariable Long applicantId) {
        try {
            accompanyService.rejectApplication(accompanyId, applicantId);
            return ResponseEntity.ok("Accompany application rejected."); // Changed to OK as it's a successful rejection
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // 동행 멤버 내보내기 (호스트)
    @DeleteMapping("/{accompanyId}/remove-participant/{participantId}")
    public ResponseEntity<String> removeParticipant(@PathVariable Long accompanyId, @PathVariable Long participantId) {
        try {
            accompanyService.removeParticipant(accompanyId, participantId);
            return ResponseEntity.ok("Participant removed from accompany.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // 동행 마감 (호스트)
    @PatchMapping("/{accompanyId}/close")
    public ResponseEntity<String> closeAccompany(@PathVariable Long accompanyId) {
        try {
            accompanyService.closeAccompany(accompanyId);
            return ResponseEntity.ok("Accompany closed successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // 동행 삭제 (기존 메서드 수정)
    @DeleteMapping("/{id}") // 기존 @DeleteMapping("/delete/{id}")를 @DeleteMapping("/{id}")로 변경
    public ResponseEntity<String> deleteAccompany(@PathVariable Long id) {
        try {
            accompanyService.deleteAccompany(id);
            return ResponseEntity.ok("Accompany deleted successfully.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // 채팅방 접근 권한 확인
    @GetMapping("/{accompanyId}/chat-access")
    public ResponseEntity<Map<String, Object>> checkChatAccess(@PathVariable Long accompanyId, @RequestParam Long userId) {
        try {
            boolean hasAccess = accompanyService.canUserAccessChat(accompanyId, userId);
            Optional<Accompany> accompanyOpt = accompanyService.getAccompanyById(accompanyId);
            
            if (accompanyOpt.isPresent()) {
                Accompany accompany = accompanyOpt.get();
                return ResponseEntity.ok(Map.of(
                    "canAccess", hasAccess,
                    "isCompleted", accompany.getStatus() == Accompany.AccompanyStatus.COMPLETED,
                    "isParticipant", hasAccess,
                    "message", hasAccess ? "채팅 접근 가능" : "채팅 접근 불가"
                ));
            }
            
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // 읽지 않은 동행 신청 개수 조회
    @GetMapping("/{accompanyId}/unread-applications")
    public ResponseEntity<Map<String, Object>> getUnreadApplications(@PathVariable Long accompanyId, @RequestParam Long hostId) {
        try {
            long unreadCount = accompanyService.countUnreadApplications(accompanyId, hostId);
            return ResponseEntity.ok(Map.of("unreadCount", unreadCount));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // 동행 신청 '읽음'으로 표시
    @PostMapping("/{accompanyId}/mark-applications-viewed")
    public ResponseEntity<String> markApplicationsViewed(@PathVariable Long accompanyId, @RequestParam Long hostId) {
        try {
            accompanyService.markApplicationsViewed(accompanyId, hostId);
            return ResponseEntity.ok("Applications marked as viewed.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    // 동행 관리 데이터 조회 (신청자 목록 + 참가자 목록)
    @GetMapping("/{accompanyId}")
    public ResponseEntity<Map<String, Object>> getAccompanyManagementData(
            @PathVariable Long accompanyId, 
            @RequestParam(required = false) Long userId) {
        try {
            Optional<Accompany> accompanyOpt = accompanyService.getAccompanyById(accompanyId);
            if (accompanyOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            Accompany accompany = accompanyOpt.get();
            
            // 기본 동행 정보
            AccompanyDetailResponse accompanyInfo = new AccompanyDetailResponse(accompany);
            
            // 사용자별 신청 상태 설정 (기존 로직과 동일)
            if (userId != null) {
                List<AccompanyDetailResponse> userApplications = accompanyService.findAppliedAccompanies(userId);
                AccompanyDetailResponse userApplication = userApplications.stream()
                    .filter(app -> app.getId().equals(accompanyId))
                    .findFirst()
                    .orElse(null);
                
                if (userApplication != null) {
                    accompanyInfo.setUserApplicationStatus(userApplication.getUserApplicationStatus());
                } else {
                    accompanyInfo.setUserApplicationStatus(null);
                }
                
            }
            
            // 신청자 목록 조회 (PENDING 상태인 사용자들)
            List<Map<String, Object>> applicants = accompanyService.getApplicantsByAccompanyId(accompanyId)
                    .stream()
                    .map(applicant -> {
                        Map<String, Object> applicantData = new HashMap<>();
                        applicantData.put("id", applicant.getUserId());
                        applicantData.put("email", applicant.getEmail());
                        applicantData.put("nickname", applicant.getNickname());
                        applicantData.put("gender", applicant.getGender());
                        applicantData.put("age", applicant.getAge());
                        applicantData.put("profileImage", applicant.getProfileImage());
                        applicantData.put("tags", applicant.getTags());
                        return applicantData;
                    })
                    .collect(Collectors.toList());
            
            // 참가자 목록 조회 (ACCEPTED 상태인 사용자들 + 호스트)
            List<Map<String, Object>> participants = accompanyService.getParticipantsByAccompanyId(accompanyId)
                    .stream()
                    .map(participant -> {
                        Map<String, Object> participantData = new HashMap<>();
                        participantData.put("id", participant.getUserId());
                        participantData.put("email", participant.getEmail());
                        participantData.put("nickname", participant.getNickname());
                        participantData.put("gender", participant.getGender());
                        participantData.put("age", participant.getAge());
                        participantData.put("profileImage", participant.getProfileImage());
                        participantData.put("tags", participant.getTags());
                        participantData.put("isHost", participant.getNickname().equals(accompany.getHost().getNickname()));
                        return participantData;
                    })
                    .collect(Collectors.toList());
            
            // 응답 데이터 구성
            Map<String, Object> response = new HashMap<>();
            response.put("accompanyInfo", accompanyInfo);
            response.put("applicants", applicants);
            response.put("participants", participants);
            response.put("applications", applicants); // 호환성을 위해 동일한 데이터를 applications로도 제공
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "동행 관리 데이터 조회 중 오류가 발생했습니다: " + e.getMessage()));
        }
    }
}