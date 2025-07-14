package Tourmate.accompany.controller;

import Tourmate.accompany.dto.PostcardCreateRequest;
import Tourmate.accompany.dto.PostcardResponse;
import Tourmate.accompany.dto.PostcardSimpleResponse;
import Tourmate.accompany.dto.PostcardUpdateRequest;
import Tourmate.accompany.service.PostcardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class PostcardController {

    private final PostcardService postcardService;

    // TODO: 인증 정보에서 사용자 이메일 가져오기
    private String getCurrentUserEmail() {
        // 임시로 하드코딩된 이메일 사용
        return "test@test.com";
    }

    @PostMapping("/tours/{tourId}/postcards")
    public ResponseEntity<PostcardResponse> createPostcard(@PathVariable("tourId") Long tourId, @RequestBody PostcardCreateRequest request) {
        String userEmail = getCurrentUserEmail();
        PostcardResponse response = postcardService.createPostcard(userEmail, tourId, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/postcards/{postcardId}")
    public ResponseEntity<PostcardResponse> getPostcard(@PathVariable("postcardId") Long postcardId) {
        PostcardResponse response = postcardService.getPostcard(postcardId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tours/{tourId}/postcards")
    public ResponseEntity<List<PostcardSimpleResponse>> getPostcardsByTour(@PathVariable("tourId") Long tourId) {
        List<PostcardSimpleResponse> response = postcardService.getPostcardsByTour(tourId);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/postcards/{postcardId}")
    public ResponseEntity<PostcardResponse> updatePostcard(@PathVariable("postcardId") Long postcardId, @RequestBody PostcardUpdateRequest request) {
        PostcardResponse response = postcardService.updatePostcard(postcardId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/postcards/{postcardId}")
    public ResponseEntity<Void> deletePostcard(@PathVariable("postcardId") Long postcardId) {
        postcardService.deletePostcard(postcardId);
        return ResponseEntity.noContent().build();
    }
}
