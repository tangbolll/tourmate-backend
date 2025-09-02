package Tourmate.accompany.controller;

import Tourmate.accompany.dto.*;
import Tourmate.accompany.service.PostcardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/postcards")
public class PostcardController {

    private final PostcardService postcardService;
    private final ObjectMapper objectMapper;

    // TODO: 인증 정보에서 사용자 이메일 가져오기
    private String getCurrentUserEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
    
    // 기존 폴더에 엽서 생성 - MultipartFile 지원 추가
    @PostMapping(value = "/folders/{folderId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostcardResponse> createPostcardInExistingFolder(
            @PathVariable("folderId") Long folderId, 
            @RequestPart("postcardData") String requestJson,
            @RequestPart(value = "image", required = false) MultipartFile image) throws IOException {
        
        PostcardCreateRequest request = objectMapper.readValue(requestJson, PostcardCreateRequest.class);
        
        String userEmail = getCurrentUserEmail();
        PostcardResponse response = postcardService.createPostcardInExistingFolder(userEmail, folderId, request, image);
        return ResponseEntity.ok(response);
    }
    
    // 새 폴더에 엽서 생성 - MultipartFile 지원 추가
    @PostMapping(value = "/folders", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostcardResponse> createPostcardWithNewFolder(
            @RequestPart("folderData") String folderRequestJson,
            @RequestPart("postcardData") String postcardRequestJson,
            @RequestPart(value = "image", required = false) MultipartFile image) throws IOException {
        
        PostcardFolderCreateRequest folderRequest = objectMapper.readValue(folderRequestJson, PostcardFolderCreateRequest.class);
        PostcardCreateRequest postcardRequest = objectMapper.readValue(postcardRequestJson, PostcardCreateRequest.class);

        String userEmail = getCurrentUserEmail();
        PostcardResponse response = postcardService.createPostcardWithNewFolder(userEmail, folderRequest, postcardRequest, image);
        return ResponseEntity.ok(response);
    }
    
    // 엽서 불러오기 (폴더로)
    @GetMapping("/folders/{folderId}/postcards")
    public ResponseEntity<List<PostcardSimpleResponse>> getPostcardsByFolder(@PathVariable("folderId") Long folderId) {
        List<PostcardSimpleResponse> response = postcardService.getPostcardsByFolder(folderId);
        return ResponseEntity.ok(response);
    }
    
    // 엽서 수정 - MultipartFile 지원 추가
    @PutMapping(value = "/{postcardId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PostcardResponse> updatePostcard(
            @PathVariable("postcardId") Long postcardId, 
            @RequestPart("postcardData") String requestJson,
            @RequestPart(value = "image", required = false) MultipartFile image) throws IOException {
        
        PostcardUpdateRequest request = objectMapper.readValue(requestJson, PostcardUpdateRequest.class);

        PostcardResponse response = postcardService.updatePostcard(postcardId, request, image);
        return ResponseEntity.ok(response);
    }

    // 엽서 공개범위 수정
    @PostMapping("/{id}/toggle-public")
    public ResponseEntity<PostcardPublicResponse> togglePublicScope(@PathVariable Long id) {
        boolean isPublic = postcardService.togglePublicScope(id);

        if (isPublic) {
            PostcardPublicResponse response = postcardService.getPostcardPublicResponse(id);
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.noContent().build();
        }
    }

    @PostMapping("/{id}/update-public-details")
    public ResponseEntity<Void> updatePublicDetails(
            @PathVariable Long id,
            @RequestBody PostCardPublicDetailsRequest request) {

        postcardService.updatePublicDetails(id, request.getTitle(), request.getStartDate(), request.getEndDate(), request.getLocation());
        return ResponseEntity.ok().build();
    }

    // 엽서 삭제
    @DeleteMapping("/{postcardId}")
    public ResponseEntity<Void> deletePostcard(@PathVariable("postcardId") Long postcardId) {
        postcardService.deletePostcard(postcardId);
        return ResponseEntity.noContent().build();
    }

    // 엽서보드 조회
    @GetMapping("/favorites")
    public ResponseEntity<List<PostcardSimpleResponse>> getFavoritePostcards(@RequestParam String userEmail) {
        List<PostcardSimpleResponse> favoritePostcards = postcardService.getFavoritePostcards(userEmail);
        return ResponseEntity.ok(favoritePostcards);
    }

    // 폴더목록 조회
    @GetMapping("/folders")
    public ResponseEntity<List<PostcardFolderResponse>> getFoldersByUser(@RequestParam String userEmail) {
        List<PostcardFolderResponse> folders = postcardService.getFoldersByUser(userEmail);
        return ResponseEntity.ok(folders);
    }

    // 엽서 폴더 수정
    @PutMapping("/folders/{folderId}")
    public ResponseEntity<Void> updateFolder(@PathVariable Long folderId,
                                             @RequestBody PostcardFolderUpdateRequest request) {
        postcardService.updateFolder(folderId, request);
        return ResponseEntity.noContent().build();
    }

    // 엽서 폴더 삭제
    @DeleteMapping("/folders/{folderId}")
    public ResponseEntity<Void> deleteFolder(@PathVariable Long folderId) {
        postcardService.deleteFolder(folderId);
        return ResponseEntity.noContent().build();
    }

    // 엽서 스크랩
    @PostMapping("/{postcardId}/scrap")
    public ResponseEntity<Void> scrapPostcard(@PathVariable Long postcardId, @RequestParam Long userId) {
        postcardService.scrapPostcard(userId, postcardId);
        return ResponseEntity.noContent().build();
    }

    // 엽서 스크랩 취소
    @DeleteMapping("/{postcardId}/scrap")
    public ResponseEntity<Void> unscrapPostcard(@PathVariable Long postcardId, @RequestParam Long userId) {
        postcardService.unscrapPostcard(userId, postcardId);
        return ResponseEntity.noContent().build();
    }

    // 사용자가 스크랩한 엽서 목록 조회
    @GetMapping("/users/{userId}/scrapped")
    public ResponseEntity<List<PostcardSimpleResponse>> getScrappedPostcards(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "newest") String sortBy) {
        List<PostcardSimpleResponse> scrappedPostcards = postcardService.getScrappedPostcards(userId, sortBy);
        return ResponseEntity.ok(scrappedPostcards);
    }

    // 엽서 좋아요
    @PostMapping("/{postcardId}/like")
    public ResponseEntity<Void> likePostcard(@PathVariable Long postcardId, @RequestParam Long userId) {
        postcardService.likePostcard(userId, postcardId);
        return ResponseEntity.noContent().build();
    }

    // 엽서 좋아요 취소
    @DeleteMapping("/{postcardId}/like")
    public ResponseEntity<Void> unlikePostcard(@PathVariable Long postcardId, @RequestParam Long userId) {
        postcardService.unlikePostcard(userId, postcardId);
        return ResponseEntity.noContent().build();
    }

    // 사용자가 좋아요한 엽서 목록 조회
    @GetMapping("/users/{userId}/liked")
    public ResponseEntity<List<PostcardSimpleResponse>> getLikedPostcards(@PathVariable Long userId) {
        List<PostcardSimpleResponse> likedPostcards = postcardService.getLikedPostcards(userId);
        return ResponseEntity.ok(likedPostcards);
    }

    // 엽서 신고
    @PostMapping("/{postcardId}/report")
    public ResponseEntity<String> reportPostcard(
            @PathVariable Long postcardId,
            @RequestParam Long userId,
            @RequestBody ReportRequest request) {

        postcardService.reportPostcard(postcardId, userId, request.getReason());
        return ResponseEntity.ok("신고가 접수되었습니다.");
    }

    // 신고 요청 DTO
    public static class ReportRequest {
        private String reason;

        public String getReason() {
            return reason;
        }

        public void setReason(String reason) {
            this.reason = reason;
        }
    }
}
}