package Tourmate.accompany.service;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.Postcard;
import Tourmate.accompany.domain.PostcardFolder;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.*;
import Tourmate.accompany.repository.MyTourRepository;
import Tourmate.accompany.repository.PostcardFolderRepository;
import Tourmate.accompany.repository.PostcardRepository;
import Tourmate.accompany.repository.UserRepository;
import Tourmate.accompany.repository.PostcardScrapRepository;
import Tourmate.accompany.repository.PostcardLikeRepository;
import Tourmate.accompany.domain.PostcardScrap;
import Tourmate.accompany.domain.PostcardLike;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PostcardService {

    private final PostcardRepository postcardRepository;
    private final PostcardFolderRepository postcardFolderRepository;
    private final UserRepository userRepository;
    private final PostcardScrapRepository postcardScrapRepository;
    private final PostcardLikeRepository postcardLikeRepository;


    // 엽서 생성(기존 폴더에 추가)
    @Transactional
    public PostcardResponse createPostcardInExistingFolder(String userEmail, Long folderId, PostcardCreateRequest request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

        PostcardFolder folder = postcardFolderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("해당 폴더가 없습니다."));

        Postcard postcard = Postcard.createPostcard(
                user,
                folder,
                request.getContent(),
                request.getImageUrl(),
                request.getPostcardType()
        );

        postcardRepository.save(postcard);

        return new PostcardResponse(postcard);
    }


    public Page<PostcardSimpleResponse> getPostcardFeed(Pageable pageable) {
        Page<Postcard> postcards = postcardRepository.findAllByOrderByCreatedAtDesc(pageable);
        return postcards.map(PostcardSimpleResponse::new);
    }

    // 엽서 생성(새 폴더에 추가), 엽서 폴더 생성
    @Transactional
    public PostcardResponse createPostcardWithNewFolder(String userEmail, PostcardFolderCreateRequest folderRequest, PostcardCreateRequest postcardRequest) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

        PostcardFolder newFolder = PostcardFolder.createPostcardFolder(user, folderRequest.getTitle(), folderRequest.getStartDate(), folderRequest.getEndDate());
        postcardFolderRepository.save(newFolder);

        // postcardType을 Enum으로 매핑
        Long postcardType = postcardRequest.getPostcardType() != null ? postcardRequest.getPostcardType() : 1L; // 기본값 1L 지정
        // PostcardImageType imageType = PostcardImageType.fromCode(postcardType); // 이 코드는 사용되지 않습니다.

        Postcard postcard = Postcard.createPostcard(
                user,
                newFolder,
                postcardRequest.getContent(),
                postcardRequest.getImageUrl(),
                postcardType
        );
        postcardRepository.save(postcard);

        return new PostcardResponse(postcard);
    }
    
    // ⭐️ 오류를 해결하기 위해 Postcard를 PostcardResponse로 변환합니다.
    // 이 메서드는 AccompanyHomeController에서 호출됩니다.
    @Transactional(readOnly = true)
    public PostcardResponse getPostcard(Long postcardId) {
        Postcard postcard = postcardRepository.findById(postcardId)
                .orElseThrow(() -> new NoSuchElementException("해당 엽서를 찾을 수 없습니다."));
        return new PostcardResponse(postcard);
    }

    // 엽서 불러오기 (ID로)
    @Transactional(readOnly = true)
    public PostcardPublicResponse getPostcardById(Long id) {
        Postcard postcard = postcardRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("해당 엽서를 찾을 수 없습니다."));

        return new PostcardPublicResponse(postcard);
    }
    // publicResponse로 변환
    @Transactional(readOnly = true)
    public PostcardPublicResponse getPostcardPublicResponse(Long id) {
        Postcard postcard = postcardRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("해당 엽서를 찾을 수 없습니다."));
        return new PostcardPublicResponse(postcard);
    }


    // 엽서 불러오기 (폴더로)
    @Transactional
    public List<PostcardSimpleResponse> getPostcardsByFolder(Long folderId) {
        PostcardFolder folder = postcardFolderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("해당 폴더가 없습니다."));

        List<Postcard> postcards = folder.getPostcards();

        return postcards.stream()
                .map(PostcardSimpleResponse::new)
                .collect(Collectors.toList());
    }
    // 엽서 수정
    @Transactional
    public PostcardResponse updatePostcard(Long postcardId, PostcardUpdateRequest request) {
        Postcard postcard = postcardRepository.findById(postcardId).orElseThrow(() -> new IllegalArgumentException("해당 엽서가 없습니다."));
        postcard.updatePostcard(request.getTitle(), request.getStartDate(), request.getEndDate(), request.getContent(), request.getImageUrl(), request.getPostcardType());
        return new PostcardResponse(postcard);
    }

    // 엽서 공개범위 수정
    // 공개범위 토글 메서드
    @Transactional
    public boolean togglePublicScope(Long postcardId) {
        Postcard postcard = postcardRepository.findById(postcardId)
                .orElseThrow(() -> new NoSuchElementException("해당 엽서를 찾을 수 없습니다."));

        boolean newState = postcard.togglePublicScope();

        // 별도의 save 호출 불필요, 트랜잭션 커밋 시 변경감지로 DB 업데이트됨.
        return newState;
    }

    // 공개된 엽서 설정
    @Transactional
    public void updatePublicDetails(Long postcardId, String title, LocalDate startDate, LocalDate endDate, String location) {
        Postcard postcard = postcardRepository.findById(postcardId)
                .orElseThrow(() -> new IllegalArgumentException("해당 엽서를 찾을 수 없습니다."));

        postcard.setPublicDetails(title, startDate, endDate, location);
    }

    // 엽서 삭제
    @Transactional
    public void deletePostcard(Long postcardId) {
        Postcard postcard = postcardRepository.findById(postcardId).orElseThrow(() -> new IllegalArgumentException("해당 엽서가 없습니다."));
        postcardRepository.delete(postcard);
    }

    // 엽서보드 조회
    @Transactional(readOnly = true)
    public List<PostcardSimpleResponse> getFavoritePostcards(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

        List<Postcard> favoritePostcards = postcardRepository.findByUserAndIsFavoriteTrue(user);

        return favoritePostcards.stream()
                .map(PostcardSimpleResponse::new)
                .collect(Collectors.toList());
    }

    // 폴더목록 조회
    @Transactional(readOnly = true)
    public List<PostcardFolderResponse> getFoldersByUser(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("유저 없음"));

        List<PostcardFolder> folders = postcardFolderRepository.findByUser(user);
        return folders.stream()
                .map(PostcardFolderResponse::new)
                .collect(Collectors.toList());
    }

    // 엽서 폴더 수정
    @Transactional
    public void updateFolder(Long folderId, PostcardFolderUpdateRequest request) {
        PostcardFolder folder = postcardFolderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("폴더 없음"));

        folder.updatePostcardFolder(request.getTitle(), request.getStartDate(), request.getEndDate());
    }

    // 엽서 폴더 삭제
    @Transactional
    public void deleteFolder(Long folderId) {
        PostcardFolder folder = postcardFolderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("폴더 없음"));

        postcardFolderRepository.delete(folder);
    }


    @Transactional
    public void reportPostcard(Long postcardId, String reason) {
        Postcard postcard = postcardRepository.findById(postcardId)
                .orElseThrow(() -> new IllegalArgumentException("해당 엽서가 없습니다."));
        // 실제 신고 처리 로직 (예: 신고 테이블에 저장, 관리자에게 알림 등)
        System.out.println("엽서 신고 접수: Postcard ID = " + postcardId + ", Reason = " + reason);
        // TODO: 신고 내용을 데이터베이스에 저장하거나 관리자에게 알림을 보내는 로직 추가
    }

    // 엽서 스크랩
    @Transactional
    public void scrapPostcard(Long userId, Long postcardId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));
        Postcard postcard = postcardRepository.findById(postcardId)
                .orElseThrow(() -> new IllegalArgumentException("해당 엽서가 없습니다."));

        if (postcardScrapRepository.findByUser_UserIdAndPostcard_Id(userId, postcardId).isPresent()) {
            throw new IllegalStateException("이미 스크랩한 엽서입니다.");
        }

        PostcardScrap postcardScrap = PostcardScrap.createPostcardScrap(user, postcard);
        postcardScrapRepository.save(postcardScrap);
        postcard.incrementScrapCount(); // 스크랩 수 증가
    }

    // 엽서 스크랩 취소
    @Transactional
    public void unscrapPostcard(Long userId, Long postcardId) {
        PostcardScrap postcardScrap = postcardScrapRepository.findByUser_UserIdAndPostcard_Id(userId, postcardId)
                .orElseThrow(() -> new IllegalStateException("스크랩하지 않은 엽서입니다.")); // 여기 괄호가 빠져있었습니다.

        postcardScrapRepository.delete(postcardScrap);
        postcardScrap.getPostcard().decrementScrapCount(); // 스크랩 수 감소
    }

    // 사용자가 스크랩한 엽서 목록 조회 - 정렬 옵션 추가
        @Transactional(readOnly = true)
        public List<PostcardSimpleResponse> getScrappedPostcards(Long userId) {
        List<PostcardScrap> scrappedPostcards = postcardScrapRepository.findByUser_UserIdOrderByCreatedAtDesc(userId);
        return scrappedPostcards.stream()
                .map(PostcardSimpleResponse::new) // 새로운 생성자 사용
                .collect(Collectors.toList());
        }

        @Transactional(readOnly = true)
        public List<PostcardSimpleResponse> getScrappedPostcards(Long userId, String sortBy) {
        List<PostcardScrap> scrappedPostcards;
        
        if ("closestTrip".equals(sortBy)) {
                // 여행시작일 가까운 순
                scrappedPostcards = postcardScrapRepository.findByUser_UserIdOrderByPostcardStartDateAsc(userId);
        } else {
                // 기본값: 스크랩한 엽서 순 (최신 스크랩순)
                scrappedPostcards = postcardScrapRepository.findByUser_UserIdOrderByCreatedAtDesc(userId);
        }
        
        return scrappedPostcards.stream()
                .map(PostcardSimpleResponse::new)
                .collect(Collectors.toList());
        }

    // 사용자가 좋아요한 엽서 목록 조회
    @Transactional(readOnly = true)
    public List<PostcardSimpleResponse> getLikedPostcards(Long userId) {
        List<PostcardLike> likedPostcards = postcardLikeRepository.findByUser_UserId(userId);
        return likedPostcards.stream()
                .map(postcardLike -> new PostcardSimpleResponse(postcardLike.getPostcard()))
                .collect(Collectors.toList());
    }

    // 엽서 좋아요
    @Transactional
    public void likePostcard(Long userId, Long postcardId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));
        Postcard postcard = postcardRepository.findById(postcardId)
                .orElseThrow(() -> new IllegalArgumentException("해당 엽서가 없습니다."));

        if (postcardLikeRepository.findByUser_UserIdAndPostcard_Id(userId, postcardId).isPresent()) {
            throw new IllegalStateException("이미 좋아요를 누른 엽서입니다.");
        }

        PostcardLike postcardLike = PostcardLike.createPostcardLike(user, postcard);
        postcardLikeRepository.save(postcardLike);
        postcard.incrementLikeCount(); // 좋아요 수 증가
    }

    // 엽서 좋아요 취소
    @Transactional
    public void unlikePostcard(Long userId, Long postcardId) {
        PostcardLike postcardLike = postcardLikeRepository.findByUser_UserIdAndPostcard_Id(userId, postcardId)
                .orElseThrow(() -> new IllegalStateException("좋아요를 누르지 않은 엽서입니다."));

        postcardLikeRepository.delete(postcardLike);
        postcardLike.getPostcard().decrementLikeCount(); // 좋아요 수 감소
    }
}
