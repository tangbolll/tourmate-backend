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

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PostcardService {

    private final PostcardRepository postcardRepository;
    private final UserRepository userRepository;
    private final MyTourRepository myTourRepository;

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
}
