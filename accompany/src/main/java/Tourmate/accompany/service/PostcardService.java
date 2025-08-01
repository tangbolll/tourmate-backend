package Tourmate.accompany.service;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.Postcard;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.PostcardCreateRequest;
import Tourmate.accompany.dto.PostcardResponse;
import Tourmate.accompany.dto.PostcardSimpleResponse;
import Tourmate.accompany.dto.PostcardUpdateRequest;
import Tourmate.accompany.repository.MyTourRepository;
import Tourmate.accompany.repository.PostcardRepository;
import Tourmate.accompany.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PostcardService {

    private final PostcardRepository postcardRepository;
    private final UserRepository userRepository;
    private final MyTourRepository myTourRepository;

    public Page<PostcardSimpleResponse> getPostcardFeed(Pageable pageable) {
        Page<Postcard> postcards = postcardRepository.findAllByOrderByCreatedAtDesc(pageable);
        return postcards.map(PostcardSimpleResponse::new);
    }

    @Transactional
    public PostcardResponse createPostcard(String userEmail, Long tourId, PostcardCreateRequest request) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));
        MyTour myTour = myTourRepository.findById(tourId).orElseThrow(() -> new IllegalArgumentException("해당 여행이 없습니다."));

        Postcard postcard = Postcard.createPostcard(user, myTour, request.getTitle(), request.getContent(), request.getImageUrl());
        postcardRepository.save(postcard);

        return new PostcardResponse(postcard);
    }

    public PostcardResponse getPostcard(Long postcardId) {
        Postcard postcard = postcardRepository.findById(postcardId).orElseThrow(() -> new IllegalArgumentException("해당 엽서가 없습니다."));
        return new PostcardResponse(postcard);
    }

    public List<PostcardSimpleResponse> getPostcardsByTour(Long tourId) {
        List<Postcard> postcards = postcardRepository.findByMyTourId(tourId);
        return postcards.stream()
                .map(PostcardSimpleResponse::new)
                .collect(Collectors.toList());
    }

    @Transactional
    public PostcardResponse updatePostcard(Long postcardId, PostcardUpdateRequest request) {
        Postcard postcard = postcardRepository.findById(postcardId).orElseThrow(() -> new IllegalArgumentException("해당 엽서가 없습니다."));
        postcard.updatePostcard(request.getTitle(), request.getContent(), request.getImageUrl());
        return new PostcardResponse(postcard);
    }

    @Transactional
    public void deletePostcard(Long postcardId) {
        Postcard postcard = postcardRepository.findById(postcardId).orElseThrow(() -> new IllegalArgumentException("해당 엽서가 없습니다."));
        postcardRepository.delete(postcard);
    }

    @Transactional
    public void reportPostcard(Long postcardId, String reason) {
        Postcard postcard = postcardRepository.findById(postcardId)
                .orElseThrow(() -> new IllegalArgumentException("해당 엽서가 없습니다."));
        // 실제 신고 처리 로직 (예: 신고 테이블에 저장, 관리자에게 알림 등)
        System.out.println("엽서 신고 접수: Postcard ID = " + postcardId + ", Reason = " + reason);
        // TODO: 신고 내용을 데이터베이스에 저장하거나 관리자에게 알림을 보내는 로직 추가
    }
}
