package Tourmate.accompany.service;

import Tourmate.accompany.domain.*;
import Tourmate.accompany.dto.*;
import Tourmate.accompany.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import io.awspring.cloud.s3.S3Template;
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PostcardService {


    private final PostcardRepository postcardRepository;
    private final PostcardFolderRepository postcardFolderRepository;
    private final UserRepository userRepository;
    private final PostcardScrapRepository postcardScrapRepository;
    private final PostcardLikeRepository postcardLikeRepository;
    private final S3Template s3Template;
    private final PostcardReportRepository postcardReportRepository;

    private static final int REPORT_THRESHOLD = 5;


    @Value("${spring.cloud.aws.s3.bucket}")
    private String bucketName;

    @Value("${spring.cloud.aws.s3.url}")
    private String s3Url;

    // 엽서 생성(기존 폴더에 추가) - MultipartFile을 인자로 받도록 수정
    @Transactional
    public PostcardResponse createPostcardInExistingFolder(String userEmail, Long folderId, PostcardCreateRequest request, MultipartFile image) throws IOException {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

        PostcardFolder folder = postcardFolderRepository.findById(folderId)
                .orElseThrow(() -> new IllegalArgumentException("해당 폴더가 없습니다."));

        // S3에 이미지를 업로드하고 URL을 생성
        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            String originalFilename = image.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
            String s3Key = "postcards/" + uniqueFileName;
            
            // S3Template을 사용하여 업로드
            s3Template.upload(bucketName, s3Key, image.getInputStream());
            
            // URL 생성
            imageUrl = s3Url + s3Key;
        }

        Postcard postcard = Postcard.createPostcard(
                user,
                folder,
                request.getContent(),
                imageUrl,
                request.getPostcardType()
        );

        postcardRepository.save(postcard);

        return new PostcardResponse(postcard);
    }

    // 엽서 피드 (공개된 것만 보여주기)
    public Page<PostcardSimpleResponse> getPostcardFeed(Pageable pageable) {
        Page<Postcard> postcards = postcardRepository.findAllByPublicScopeOrderByCreatedAtDesc(1, pageable);
        return postcards.map(PostcardSimpleResponse::new);
    }

    // 엽서 생성(새 폴더에 추가), 엽서 폴더 생성 - MultipartFile을 인자로 받도록 수정
    @Transactional
    public PostcardResponse createPostcardWithNewFolder(String userEmail, PostcardFolderCreateRequest folderRequest, PostcardCreateRequest postcardRequest, MultipartFile image) throws IOException {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

        PostcardFolder newFolder = PostcardFolder.createPostcardFolder(user, folderRequest.getTitle(), folderRequest.getStartDate(), folderRequest.getEndDate());
        postcardFolderRepository.save(newFolder);

        // S3에 이미지를 업로드하고 URL을 생성
        String imageUrl = null;
        if (image != null && !image.isEmpty()) {
            String originalFilename = image.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
            String s3Key = "postcards/" + uniqueFileName;
            
            // S3Template을 사용하여 업로드
            s3Template.upload(bucketName, s3Key, image.getInputStream());
            
            // URL 생성
            imageUrl = s3Url + s3Key;
        }
        
        // postcardType을 Enum으로 매핑
        Long postcardType = postcardRequest.getPostcardType() != null ? postcardRequest.getPostcardType() : 1L;

        Postcard postcard = Postcard.createPostcard(
                user,
                newFolder,
                postcardRequest.getContent(),
                imageUrl,
                postcardType
        );
        postcardRepository.save(postcard);

        return new PostcardResponse(postcard);
    }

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
    
    // 엽서 수정 - MultipartFile을 인자로 받도록 수정
    @Transactional
    public PostcardResponse updatePostcard(Long postcardId, PostcardUpdateRequest request, MultipartFile image) throws IOException {
        Postcard postcard = postcardRepository.findById(postcardId)
                .orElseThrow(() -> new IllegalArgumentException("해당 엽서가 없습니다."));
        
        // S3에 이미지를 업로드하고 URL을 생성
        String newImageUrl = postcard.getImageUrl();
        if (image != null && !image.isEmpty()) {
            String originalFilename = image.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
            String s3Key = "postcards/" + uniqueFileName;
            
            // S3Template을 사용하여 업로드
            s3Template.upload(bucketName, s3Key, image.getInputStream());
            
            // URL 생성
            newImageUrl = s3Url + s3Key;
        }
        
        postcard.updatePostcard(request.getTitle(), request.getStartDate(), request.getEndDate(), request.getContent(), newImageUrl, request.getPostcardType());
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

        if (postcard.getPublicScope() != 1) {
            throw new IllegalStateException("비공개 상태인 엽서는 공개 세부 정보를 수정할 수 없습니다.");
        }

        postcard.setPublicDetails(title, startDate, endDate, location);
    }

    // 엽서 삭제
    @Transactional
    public void deletePostcard(Long postcardId) {
        Postcard postcard = postcardRepository.findById(postcardId)
                .orElseThrow(() -> new IllegalArgumentException("해당 엽서가 없습니다."));
        postcardRepository.delete(postcard);
    }

    // 엽서보드 조회
    @Transactional(readOnly = true)
    public List<PostcardSimpleResponse> getFavoritePostcards(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."));

        // 👇 기존 코드를 아래 코드로 변경
        List<Postcard> favoritePostcards = postcardRepository.findByUserAndIsFavoriteTrueAndPublicScope(user, 1);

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
                .orElseThrow(() -> new IllegalStateException("스크랩하지 않은 엽서입니다."));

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

    //엽서 신고
    @Transactional
    public void reportPostcard(Long postcardId, Long userId, String reason) {
        Postcard postcard = postcardRepository.findById(postcardId)
                .orElseThrow(() -> new NoSuchElementException("해당 엽서를 찾을 수 없습니다."));
        User reporter = userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("신고자를 찾을 수 없습니다."));

        // 중복 신고 방지 (예: 같은 유저가 같은 엽서를 여러 번 신고 못하게)
        boolean alreadyReported = postcardReportRepository
                .existsByPostcard_IdAndReporter_UserId(postcardId, userId);
        if (alreadyReported) {
            throw new IllegalStateException("이미 신고한 엽서입니다.");
        }

        // 신고 기록 생성 및 저장
        PostcardReport report = PostcardReport.createReport(postcard, reporter, reason);
        postcardReportRepository.save(report);

        // 신고 누적 수 증가
        postcard.incrementReportCount();

        // 신고 횟수 임계치 초과 시 차단 상태 변경
        if (postcard.getReportCount() >= REPORT_THRESHOLD && !postcard.isBlocked()) {
            postcard.changeStatusToBlocked();
        }
    }

}