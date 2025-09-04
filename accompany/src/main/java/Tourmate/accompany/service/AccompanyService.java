package Tourmate.accompany.service;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.AccompanyLike;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.*;
import Tourmate.accompany.repository.AccompanyLikeRepository;
import Tourmate.accompany.repository.AccompanyRepository;
import Tourmate.accompany.repository.UserRepository;
import Tourmate.accompany.repository.AccompanyStatusRepository;
import Tourmate.accompany.domain.AccompanyStatus;
import Tourmate.accompany.domain.AccompanyStatus.ApplicationStatus;
import Tourmate.accompany.service.ChatRoomService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import io.awspring.cloud.s3.S3Template;

import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;

@Service
@Transactional
public class AccompanyService {
    private static final Logger log = LoggerFactory.getLogger(AccompanyService.class);

    // Repository 필드들
    private final AccompanyRepository accompanyRepository;
    private final UserRepository userRepository;
    private final AccompanyLikeRepository accompanyLikeRepository;
    private final AccompanyStatusRepository accompanyStatusRepository;
    private final ChatRoomService chatRoomService;
    private final EntityManager entityManager; // Added

    // S3 관련 필드들
    private final S3Template s3Template;

    @Value("${spring.cloud.aws.s3.bucket}")
    private String bucketName;

    @Value("${spring.cloud.aws.s3.url}")
    private String s3Url; // S3 URL 필드 추가

    // 생성자
    public AccompanyService(AccompanyRepository accompanyRepository, 
                           UserRepository userRepository, 
                           AccompanyLikeRepository accompanyLikeRepository, 
                           AccompanyStatusRepository accompanyStatusRepository,
                           S3Template s3Template, ChatRoomService chatRoomService, EntityManager entityManager) {
        this.accompanyRepository = accompanyRepository;
        this.userRepository = userRepository;
        this.accompanyLikeRepository = accompanyLikeRepository;
        this.accompanyStatusRepository = accompanyStatusRepository;
        this.s3Template = s3Template;
        this.chatRoomService = chatRoomService;
        this.entityManager = entityManager; // Added
    }

    @Transactional(readOnly = true) // Use readOnly for query methods
    public List<AccompanyFeedDto> getAllAccompaniesAsDto(Long userId) {
        List<Accompany> accompanies = accompanyRepository.findAllWithDetails();
        User currentUser = userRepository.findById(userId).orElse(null);

        final Map<Long, String> userApplicationStatusMap;
        if (currentUser != null) {
            List<AccompanyStatus> userApplications = accompanyStatusRepository.findByUser_UserIdWithAccompany(userId);
            userApplicationStatusMap = userApplications.stream()
                    .collect(Collectors.toMap(
                            app -> app.getAccompany().getId(),
                            app -> app.getStatus().name()
                    ));
        } else {
            userApplicationStatusMap = new HashMap<>();
        }

        return accompanies.stream()
                .map(accompany -> {
                    String userApplicationStatus = userApplicationStatusMap.get(accompany.getId());
                    return new AccompanyFeedDto(accompany, userApplicationStatus);
                })
                .collect(Collectors.toList());
    }

    // `getAllAccompanySummaries()` 메서드
    @Transactional(readOnly = true)
public List<AccompanySummaryDto> getAllAccompanySummaries() {
    LocalDate today = LocalDate.now();
    List<Accompany> accompanies = accompanyRepository.findAllWithDetails();

    return accompanies.stream()
        .filter(accompany -> accompany.getRecEndDate() != null && !accompany.getRecEndDate().isBefore(today))
        .filter(accompany -> accompany.getStatus() == Accompany.AccompanyStatus.RECRUITING)
        .map(accompany -> {
            // 🔍 디버깅 로그 추가
            System.out.println("Accompany ID: " + accompany.getId());
            System.out.println("Gender: " + accompany.getGender());
            System.out.println("Category: " + accompany.getCategory());
            System.out.println("AgeGroup: " + accompany.getAgeGroup());
            System.out.println("Tag: " + accompany.getTag());
            System.out.println("---");
            
            return new AccompanySummaryDto(
                accompany.getId(),
                accompany.getTitle(),
                accompany.getLocation(),
                accompany.getMainImageUrl(),
                accompany.getTripStartDate(),
                accompany.getTripEndDate(),
                accompany.getParticipants().size(),
                accompany.getMaxRecruit(),
                accompany.getGender(),
                accompany.getCategory(),
                accompany.getAgeGroup(),
                accompany.getTag()
            );
        })
        .collect(Collectors.toList());
}

    public Accompany save(Accompany accompany){
        return accompanyRepository.save(accompany);
    }
    // 동행 제목으로 검색
    public List<Accompany> searchByKeyword(String keyword) {
        return accompanyRepository.findByTitleLike(keyword);
    }
    // 동행 필터링 메서드들
    public static boolean hasIntersection(Set<String> set1, List<String> list2) {
        return set1.stream().anyMatch(list2::contains);
    }
    //List<String>을 받는 오버로드된 메서드 추가
    public static boolean hasIntersection(List<String> list1, List<String> list2) {
        return list1.stream().anyMatch(list2::contains);
    }

    public List<Accompany> filterAccompanyLocation(List<Accompany> list, String location) {
        return list.stream()
                .filter(accompany -> accompany.getLocation().equals(location))
                .collect(Collectors.toList());
    }

    public List<Accompany> filterAccompanyDate(List<Accompany> list, LocalDate startDate, LocalDate endDate) {
        return list.stream()
                .filter(accompany -> !accompany.getTripEndDate().isBefore(startDate))
                .filter(accompany -> !accompany.getTripEndDate().isAfter(endDate))
                .collect(Collectors.toList());
    }

    public List<Accompany> filterAccompanyGender(List<Accompany> list, String gender) {
        return list.stream()
                .filter(accompany -> accompany.getGender().equals(gender))
                .collect(Collectors.toList());
    }

    public List<Accompany> filterAccompanyAgerange(List<Accompany> list, List<String> ageRange) {
        return list.stream()
                .filter(accompany -> hasIntersection(accompany.getAgeGroup(), ageRange))
                .collect(Collectors.toList());
    }

    public List<Accompany> filterAccompanyCategory(List<Accompany> list, List<String> category) {
        return list.stream()
                .filter(accompany -> hasIntersection(accompany.getCategory(), category))
                .collect(Collectors.toList());
    }

    public List<Accompany> filterAccompany(String location, LocalDate startDate, LocalDate endDate, String gender, List<String> ageRange, List<String> category) {
        List<Accompany> list = accompanyRepository.findAllWithDetails();
        if (location != null) {
            list = filterAccompanyLocation(list, location);
        }
        if (startDate != null) {
            list = filterAccompanyDate(list, startDate, endDate);
        }
        if (gender != null) {
            list = filterAccompanyGender(list, gender);
        }
        if (!ageRange.isEmpty()) {
            list = filterAccompanyAgerange(list, ageRange);
        }
        if (!category.isEmpty()) {
            list = filterAccompanyCategory(list, category);
        }
        return list;
    }
    // 내가 만든 동행
    public List<AccompanyDetailResponse> findMyCreatedAccompanies(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User host = userOpt.get();
            List<Accompany> accompanies = accompanyRepository.findByHostWithDetails(host);
            return accompanies.stream()
                    .map(AccompanyDetailResponse::new)
                    .collect(Collectors.toList());
        } else {
            return Collections.emptyList();
        }
    }
    // 내가 참여한 동행
    public Set<Accompany> findParticipatingAccompanies(Long userId) {
        Optional<User> userOpt = userRepository.findByIdWithAccompanyList(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            return user.getAccompanyList();
        } else {
            return Collections.emptySet();
        }
    }

    // 특정 동행 세부화면
    @Transactional
    // public Optional<Accompany> getAccompanyById(Long id) {
    //     Optional<Accompany> accompanyOptional = accompanyRepository.findByIdWithDetails(id);
    //     accompanyOptional.ifPresent(accompany -> {
    //         accompany.incrementViews();
    //         accompanyRepository.save(accompany);
    //     });
    //     return accompanyOptional;
    // }

    public Optional<AccompanyDetailResponse> getAccompanyById(Long postId) {
        return accompanyRepository.findByIdWithImageUrls(postId)
                .map(accompany -> {
                    // De-duplicate imageUrls using LinkedHashSet to preserve order
                    List<String> distinctImageUrls = new ArrayList<>(new LinkedHashSet<>(accompany.getImageUrls()));
                    accompany.setImageUrls(distinctImageUrls); // Update the entity's list with distinct URLs

                    // 이미지 로그 (now should show distinct URLs)
                    System.out.println("Image URLs size (after de-duplication): " + (accompany.getImageUrls() != null ? accompany.getImageUrls().size() : "null"));
                    if (accompany.getImageUrls() != null) {
                        accompany.getImageUrls().forEach(url -> System.out.println("Image URL (after de-duplication): " + url));
                    }

                    // 조회수 증가
                    accompany.incrementViews();
                    accompanyRepository.save(accompany);

                    // Accompany -> AccompanyDetailResponse 변환
                    return new AccompanyDetailResponse(accompany);
                });
    }

    // 동행 수정
    public Accompany updateAccompany(Long id, Accompany updated) {
        Accompany existing = accompanyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("동행이 존재하지 않습니다."));
        // 필요한 필드만 업데이트 
        existing.setTitle(updated.getTitle());
        existing.setLocation(updated.getLocation());
        existing.setTripStartDate(updated.getTripStartDate());
        existing.setTripEndDate(updated.getTripEndDate());
        existing.setRecStartDate(updated.getRecStartDate());
        existing.setRecEndDate(updated.getRecEndDate());
        existing.setIntro(updated.getIntro());
        existing.setImageUrls(updated.getImageUrls());
        existing.setGender(updated.getGender());
        existing.setAgeGroup(updated.getAgeGroup());
        existing.setCategory(updated.getCategory());
        existing.setUpdateDate(updated.getUpdateDate());

        return existing;
    }

    /**
     * S3에 이미지 업로드 (S3Template 사용)
     */
    private List<String> saveImagesToS3(List<MultipartFile> images) {
        List<String> imageUrls = new ArrayList<>();

        if (images == null || images.isEmpty()) {
            return imageUrls;
        }

        for (MultipartFile image : images) {
            try {
                if (!isValidImageFile(image)) {
                    throw new RuntimeException("유효하지 않은 이미지 파일: " + image.getOriginalFilename());
                }
                
                String fileName = generateFileName(image.getOriginalFilename());
                String key = "accompany/images/" + fileName;

                // S3Template을 사용한 간단한 업로드
                s3Template.upload(bucketName, key, image.getInputStream());

                String imageUrl = s3Url + key;
                imageUrls.add(imageUrl);

            } catch (IOException e) {
                throw new RuntimeException("S3 이미지 업로드 실패: " + e.getMessage(), e);
            }
        }
        return imageUrls;
    }

    /**
     * 파일 유효성 검사
     */
    private boolean isValidImageFile(MultipartFile file) {
        if (file.isEmpty()) {
            return false;
        }
        
        String contentType = file.getContentType();
        return contentType != null && 
               (contentType.equals("image/jpeg") || 
                contentType.equals("image/png") || 
                contentType.equals("image/jpg") ||
                contentType.equals("image/webp"));
    }
    
    /**
     * 고유한 파일명 생성
     */
    private String generateFileName(String originalFilename) {
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return UUID.randomUUID().toString() + extension;
    }
    
    /**
     * S3에서 파일 삭제 (S3Template 사용)
     */
    private void deleteFileFromS3(String fileUrl) {
        try {
            String key = fileUrl.replace(s3Url, "");
            s3Template.deleteObject(bucketName, key);
        } catch (Exception e) {
            throw new RuntimeException("S3 파일 삭제 실패: " + e.getMessage(), e);
        }
    }

    /**
     * 동행 생성 메서드
     */
    public Accompany createAccompany(AccompanyCreateRequest request, List<MultipartFile> images) {
    Accompany accompany = new Accompany();
    
    // 호스트(사용자) 정보 설정
    User host = userRepository.findById(request.getUserId())
        .orElseGet(() -> {
            User newUser = new User();
            newUser.setNickname("사용자" + request.getUserId());
            newUser.setGender("ALL");
            newUser.setRegistrationDate(LocalDateTime.now());
            return userRepository.save(newUser);
        });

    accompany.setHost(host);
    accompany.getParticipants().add(host);
    accompany.setTitle(request.getTitle());
    accompany.setLocation(request.getLocation());
    accompany.setMeetPlace(request.getMeetPlace());
    accompany.setTripStartDate(request.getTravelStartDate());
    accompany.setTripEndDate(request.getTravelEndDate());
    accompany.setRecStartDate(request.getRecStartDate());
    accompany.setRecEndDate(request.getRecEndDate());
    accompany.setIntro(request.getIntro());

    // 이미지 처리 (S3 업로드)
    List<String> uploadedImageUrls = saveImagesToS3(images); // Now returns List
    
    // mainImageUrl 설정 로직 추가
    String mainImageUrl = null;
    if (uploadedImageUrls != null && !uploadedImageUrls.isEmpty()) {
        if (request.getMainImageIndex() != null && 
            request.getMainImageIndex() >= 0 && 
            request.getMainImageIndex() < uploadedImageUrls.size()) {
            // Use the specified mainImageIndex
            mainImageUrl = uploadedImageUrls.get(request.getMainImageIndex());
        } else {
            // Default to the first image if index is not provided or invalid
            mainImageUrl = uploadedImageUrls.get(0);
        }
    }
    accompany.setMainImageUrl(mainImageUrl);

    // Set all image URLs (convert List to Set for the entity)
    accompany.setImageUrls(uploadedImageUrls);
    accompany.setGender(request.getGender());
    accompany.setAgeGroup(request.getAgeGroup());
    accompany.setCategory(request.getCategory());
    accompany.setTag(request.getTag());
    accompany.setMaxRecruit(request.getMaxRecruit());

    accompany.setPostDate(LocalDateTime.now());
    accompany.setUpdateDate(LocalDateTime.now());
    accompany.setViews(0);
    accompany.setStatus(Accompany.AccompanyStatus.RECRUITING);

        // ★★★ 핵심 수정 부분 ★★★
        // 1. 양방향 관계 설정
        accompany.getParticipants().add(host); // 동행 -> 참여자(호스트)
        host.getAccompanyList().add(accompany); // 참여자(호스트) -> 동행 (관계의 주인 업데이트)

        // 2. 동행 정보 저장
        Accompany savedAccompany = accompanyRepository.save(accompany);
        // 3. 변경된 호스트 정보도 저장 (조인 테이블 participant_accompany에 반영됨)
        userRepository.save(host);

        // 4. 로그 추가
        log.info("[CREATE] 동행 생성 직후 참여자 수: {}", savedAccompany.getParticipants().size());

        return savedAccompany;

    }
    
    /**
     * 동행 수정 메서드 (S3 지원)
     */
    public Accompany updateAccompany(Long id, Accompany updated, List<MultipartFile> newImages) {
        Accompany existing = accompanyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("동행이 존재하지 않습니다."));

        if (newImages != null && !newImages.isEmpty()) {
            if (existing.getImageUrls() != null) {
                for (String imageUrl : existing.getImageUrls()) {
                    deleteFileFromS3(imageUrl);
                }
            }
            
            List<String> newImageUrls = saveImagesToS3(newImages);
            existing.setImageUrls(newImageUrls);
        }

        existing.setTitle(updated.getTitle());
        existing.setLocation(updated.getLocation());
        existing.setTripStartDate(updated.getTripStartDate());
        existing.setTripEndDate(updated.getTripEndDate());
        existing.setRecStartDate(updated.getRecStartDate());
        existing.setRecEndDate(updated.getRecEndDate());
        existing.setIntro(updated.getIntro());
        // existing.setImageUrls(updated.getImageUrls()); // This line is redundant if newImages are processed
        existing.setGender(updated.getGender());
        existing.setAgeGroup(updated.getAgeGroup());
        existing.setCategory(updated.getCategory());
        existing.setUpdateDate(LocalDateTime.now());

        return accompanyRepository.save(existing);
    }
    
    /**
     * 동행 삭제 (S3 이미지도 함께 삭제)
     */
    public void deleteAccompany(Long id){
        Accompany target = accompanyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("동행이 존재하지 않습니다."));

        if (target.getImageUrls() != null) {
            for (String imageUrl : target.getImageUrls()) {
                deleteFileFromS3(imageUrl);
            }
        }

        // 1. 동행과 관련된 모든 AccompanyStatus 삭제
        List<AccompanyStatus> applications = accompanyStatusRepository.findByAccompanyId(id);
        accompanyStatusRepository.deleteAll(applications);

        // 2. 동행과 관련된 모든 참가자(participant_accompany) 관계 해제
        // 양방향 관계이므로 각 User에서도 해당 동행을 제거해야 함
        for (User participant : new HashSet<>(target.getParticipants())) { // ConcurrentModificationException 방지
            participant.getAccompanyList().remove(target);
            userRepository.save(participant); // 변경된 User 정보 저장
        }
        target.getParticipants().clear(); // 동행의 참여자 목록 비우기
        accompanyRepository.save(target); // 변경된 동행 정보 저장 (관계 해제 반영)

        // 3. 동행 삭제
        accompanyRepository.delete(target);
    }
    // 좋아요 기능
    public boolean toggleLike(Long accompanyId, Long userId) {
        Accompany accompany = accompanyRepository.findById(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("Accompany not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Optional<AccompanyLike> existingLike = accompanyLikeRepository.findByUserAndAccompany(user, accompany);

        boolean isLiked;
        if (existingLike.isPresent()) {
            accompanyLikeRepository.delete(existingLike.get());
            isLiked = false;
        } else {
            AccompanyLike newLike = AccompanyLike.builder()
                    .user(user)
                    .accompany(accompany)
                    .build();
            accompanyLikeRepository.save(newLike);
            isLiked = true;
        }
        accompanyRepository.save(accompany);
        return isLiked;
    }

    // 사용자 신청 상태 조회
    public String getUserApplicationStatus(Long accompanyId, Long userId) {
    try {
        System.out.println("🔍 DB에서 실제 상태 조회: accompanyId=" + accompanyId + ", userId=" + userId);
        
        Accompany accompany = accompanyRepository.findById(accompanyId).orElse(null);
        User user = userRepository.findById(userId).orElse(null);
        
        if (accompany == null || user == null) {
            return null;
        }
        
        Optional<AccompanyStatus> application = accompanyStatusRepository
                .findByAccompanyAndUser(accompany, user);
        
        if (application.isPresent()) {
            String status = application.get().getStatus().toString();
            System.out.println("✅ DB에서 찾은 상태: " + status);
            return status;
        } else {
            System.out.println("❌ DB에서 상태 없음");
            return null;
        }
    } catch (Exception e) {
        System.err.println("사용자 신청 상태 조회 중 오류: " + e.getMessage());
        e.printStackTrace();
        return null;
    }
}       
    // 좋아요 개수 조회
    public int getLikeCount(Long accompanyId) {
        Accompany accompany = accompanyRepository.findById(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("Accompany not found"));
        return accompany.getLikeCount();
    }

    public boolean isAccompanyLikedByUser(Long accompanyId, Long userId) {
        Accompany accompany = accompanyRepository.findById(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("Accompany not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return accompanyLikeRepository.existsByUserAndAccompany(user, accompany);
    }

    public Map<Long, BatchLikeStatus> getBatchLikeStatus(List<Long> accompanyIds, Long userId) {
        Map<Long, BatchLikeStatus> likedStatuses = new HashMap<>();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<Accompany> accompanies = accompanyRepository.findAllById(accompanyIds);
        Map<Long, Accompany> accompanyMap = accompanies.stream().collect(Collectors.toMap(Accompany::getId, accompany -> accompany));

        List<AccompanyLike> likedAccompanyLikes = accompanyLikeRepository.findByUserAndAccompany_IdIn(user, accompanyIds);
        Set<Long> likedAccompanyIds = likedAccompanyLikes.stream()
                .map(like -> like.getAccompany().getId())
                .collect(Collectors.toSet());

        for (Long accompanyId : accompanyIds) {
            boolean isLiked = likedAccompanyIds.contains(accompanyId);
            Accompany accompany = accompanyMap.get(accompanyId);
            if (accompany != null) {
                likedStatuses.put(accompanyId, new BatchLikeStatus(isLiked, accompany.getLikeCount()));
            }
        }
        return likedStatuses;
    }
    // 동행 신청
    public AccompanyStatus applyForAccompany(Long accompanyId, Long userId) {
        log.info("Applying for accompany: accompanyId={}, userId={}", accompanyId, userId); // Added log

        Accompany accompany = accompanyRepository.findByIdWithDetails(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("Accompany not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (accompany.getParticipants().size() >= accompany.getMaxRecruit()) {
            throw new IllegalStateException("Recruitment is full.");
        }
        
        // 🔥 기존 신청 확인 - CANCELLED는 제외
        Optional<AccompanyStatus> existingApplication = accompanyStatusRepository.findByAccompanyAndUser(accompany, user);
        
        if (existingApplication.isPresent()) {
            AccompanyStatus.ApplicationStatus currentStatus = existingApplication.get().getStatus();
            
            // 🔥 CANCELLED가 아닌 경우만 "이미 신청함" 에러
            if (currentStatus != AccompanyStatus.ApplicationStatus.CANCELLED) {
                log.warn("User {} has already applied for accompany {} with status {}", userId, accompanyId, currentStatus); // Added log
                throw new IllegalStateException("User has already applied for this accompany.");
            }
            
            // 🔥 CANCELLED인 경우: 기존 레코드를 PENDING으로 변경
            existingApplication.get().setStatus(AccompanyStatus.ApplicationStatus.PENDING);
            existingApplication.get().setAppliedAt(LocalDateTime.now());
            log.info("Reactivating cancelled application for accompanyId={}, userId={}", accompanyId, userId); // Added log
            return accompanyStatusRepository.save(existingApplication.get());
        }

        // 🔥 신규 신청
        AccompanyStatus application = new AccompanyStatus();
        application.setAccompany(accompany);
        application.setUser(user);
        application.setStatus(AccompanyStatus.ApplicationStatus.PENDING);
        application.setAppliedAt(LocalDateTime.now());

        log.info("Creating new application for accompanyId={}, userId={}", accompanyId, userId); // Added log
        return accompanyStatusRepository.save(application);
    }
    // 동행 신청 취소
    public void cancelApplication(Long accompanyId, Long userId) {
        Accompany accompany = accompanyRepository.findById(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("Accompany not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        AccompanyStatus application = accompanyStatusRepository.findByAccompanyAndUser(accompany, user)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        
        // 상태를 CANCELLED로 변경하고 저장
        application.setStatus(AccompanyStatus.ApplicationStatus.CANCELLED);
        accompanyStatusRepository.save(application);
    }
    // 동행 수락 (호스트)
    @Transactional
    public void acceptApplication(Long accompanyId, Long applicantId) {
        Accompany accompany = accompanyRepository.findById(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("Accompany not found"));
        User applicant = userRepository.findById(applicantId)
                .orElseThrow(() -> new IllegalArgumentException("Applicant not found"));

        AccompanyStatus application = accompanyStatusRepository.findByAccompanyAndUser(accompany, applicant)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        if (application.getStatus() != AccompanyStatus.ApplicationStatus.PENDING) {
            throw new IllegalStateException("Application is not in PENDING status.");
        }
        // --- 디버깅 로그 시작 ---
        log.info("[ACCEPT-DEBUG] 수락 전 참여자 수: {}", accompany.getParticipants().size());

        // 1. 동행 -> 참여자 방향 관계 설정 (기존 코드)
        accompany.getParticipants().add(applicant);

        // 2. ★★★ 참여자 -> 동행 방향 관계도 설정 (누락된 부분) ★★★
        applicant.getAccompanyList().add(accompany);

        log.info("[ACCEPT-DEBUG] 메모리에서 관계 설정 후 참여자 수: {}", accompany.getParticipants().size());

        // JPA가 변경을 감지하여 저장하므로 명시적인 save 호출이 필요 없을 수 있지만,
        // 명확성을 위해 추가하는 것도 좋습니다.
        accompanyRepository.save(accompany);
        userRepository.save(applicant);
        accompanyRepository.flush(); // DB에 변경사항 즉시 반영

        Accompany reloadedAccompany = accompanyRepository.findByIdWithDetails(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("Reload failed"));
        log.info("[ACCEPT-DEBUG] DB 저장 후 다시 읽은 참여자 수: {}", reloadedAccompany.getParticipants().size()); // ★★★★★ 이게 제일 중요합니다.
        // --- 디버깅 로그 끝 ---


        application.setStatus(AccompanyStatus.ApplicationStatus.ACCEPTED);
        accompanyStatusRepository.save(application);

        if (accompany.getParticipants().size() >= accompany.getMaxRecruit()) {
            accompany.setStatus(Accompany.AccompanyStatus.COMPLETED);
            accompanyRepository.save(accompany);
        }

    }
    // 동행 신청 거절 (호스트)
    public void rejectApplication(Long accompanyId, Long applicantId) {
        Accompany accompany = accompanyRepository.findById(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("Accompany not found"));
        User applicant = userRepository.findById(applicantId)
                .orElseThrow(() -> new IllegalArgumentException("Applicant not found"));

        AccompanyStatus application = accompanyStatusRepository.findByAccompanyAndUser(accompany, applicant)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        if (application.getStatus() != AccompanyStatus.ApplicationStatus.PENDING) {
            throw new IllegalStateException("Application is not in PENDING status.");
        }

        application.setStatus(AccompanyStatus.ApplicationStatus.REJECTED);
        accompanyStatusRepository.save(application);
    }
    // 동행 멤버 내보내기 (호스트)
    public void removeParticipant(Long accompanyId, Long participantId) {
        Accompany accompany = accompanyRepository.findByIdWithDetails(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("Accompany not found"));
        User participant = userRepository.findById(participantId)
                .orElseThrow(() -> new IllegalArgumentException("Participant not found"));

        if (!accompany.getParticipants().contains(participant)) {
            throw new IllegalArgumentException("User is not a participant of this accompany.");
        }

        accompany.getParticipants().remove(participant);
        participant.getAccompanyList().remove(accompany); // 양방향 제거

        userRepository.save(participant);

        Optional<AccompanyStatus> applicationOpt = accompanyStatusRepository.findByAccompanyAndUser(accompany, participant);
        applicationOpt.ifPresent(app -> {
            app.setStatus(AccompanyStatus.ApplicationStatus.CANCELLED);
            accompanyStatusRepository.save(app);
        });    }
    // 동행 마감 (호스트)
    public void closeAccompany(Long accompanyId) {
        Accompany accompany = accompanyRepository.findById(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("Accompany not found"));
        log.info("[CLOSE] 마감 시작 시점의 참여자 수: {}", accompany.getParticipants().size());

        accompany.setStatus(Accompany.AccompanyStatus.COMPLETED);

        // 동행 마감 후 채팅방 생성/참여자 추가 로직 호출!
        chatRoomService.getOrCreateChatRoomByAccompanyId(accompanyId);
    }


    public List<AccompanyApplicationStatusDto> findAppliedAccompanies(Long userId) {
        List<AccompanyStatus> applications = accompanyStatusRepository.findByUser_UserId(userId);

        return applications.stream()
                .map(app -> {
                    AccompanyApplicationStatusDto dto = new AccompanyApplicationStatusDto(app);
                    // 실제 신청 상태를 DTO에 세팅
                    dto.setUserApplicationStatus(app.getStatus().name());
                    return dto;
                })
                .collect(Collectors.toList());
    }

@Transactional(readOnly = true)
public List<AccompanyDetailResponse> getLikedAccompanies(Long userId, String sortKey) {
    User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

    List<AccompanyLike> likedAccompanyLikes;
    
    // 정렬 키에 따라 다른 Repository 메서드 호출
    switch (sortKey) {
        case "closestRecruitment":
            likedAccompanyLikes = accompanyLikeRepository.findByUserOrderByRecEndDate(user);
            break;
        case "closestTrip":
            likedAccompanyLikes = accompanyLikeRepository.findByUserOrderByTripStartDate(user);
            break;
        case "saved":
        default:
            likedAccompanyLikes = accompanyLikeRepository.findByUserOrderBySaved(user);
            break;
    }
    
    return likedAccompanyLikes.stream()
            .map(AccompanyLike::getAccompany)
            .map(accompany -> {
                AccompanyDetailResponse response = new AccompanyDetailResponse(accompany);
                
                // 🔥 핵심 수정: mainImageUrl 설정 로직 추가
                if (response.getMainImageUrl() == null || response.getMainImageUrl().isEmpty()) {
                    List<String> imageUrls = response.getImages();
                    if (imageUrls != null && !imageUrls.isEmpty()) {
                        response.setMainImageUrl(imageUrls.get(0));
                    }
                }
                
                return response;
            })
            .collect(Collectors.toList());
}


public List<AccompanyDetailResponse> findCompletedAccompanies(Long userId) {
    return accompanyRepository.findCompletedAccompaniesForUser(
        userId, 
        Accompany.AccompanyStatus.COMPLETED,  // 내부 enum 사용
        AccompanyStatus.ApplicationStatus.ACCEPTED
    ).stream()
    .map(AccompanyDetailResponse::new)
    .collect(Collectors.toList());
}

public boolean canUserAccessChat(Long accompanyId, Long userId) {
    Optional<Accompany> accompanyOpt = accompanyRepository.findById(accompanyId);
    
    if (accompanyOpt.isEmpty()) {
        return false;
    }
    
    Accompany accompany = accompanyOpt.get();
    
    // 내부 enum 사용
    if (accompany.getStatus() != Accompany.AccompanyStatus.COMPLETED) {
        return false;
    }

    if (accompany.getHost() != null && accompany.getHost().getUserId().equals(userId)) {
        return true;
    }

    Optional<AccompanyStatus> statusOpt = accompanyStatusRepository.findByAccompanyAndUser(accompany, userRepository.findById(userId).orElse(null));
    
    return statusOpt.isPresent() && 
           statusOpt.get().getStatus() == AccompanyStatus.ApplicationStatus.ACCEPTED;
}
    // 읽지 않은 동행 신청 개수 조회
    public long countUnreadApplications(Long accompanyId, Long hostId) {
        // 호스트 검증 로직 (선택 사항이지만 보안상 권장)
        Accompany accompany = accompanyRepository.findById(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("Accompany not found"));
        if (!accompany.getHost().getUserId().equals(hostId)) {
            throw new IllegalArgumentException("User is not the host of this accompany.");
        }
        return accompanyStatusRepository.countByAccompany_IdAndAccompany_Host_UserIdAndWatchedFalse(accompanyId, hostId);
    }

    // 동행 신청을 읽음으로 표시
    @Transactional
    public void markApplicationsViewed(Long accompanyId, Long hostId) {
        // 호스트 검증 로직 (선택 사항이지만 보안상 권장)
        Accompany accompany = accompanyRepository.findById(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("Accompany not found"));
        if (!accompany.getHost().getUserId().equals(hostId)) {
            throw new IllegalArgumentException("User is not the host of this accompany.");
        }

        List<AccompanyStatus> unreadApplications = accompanyStatusRepository.findByAccompany_IdAndAccompany_Host_UserIdAndWatchedFalse(accompanyId, hostId);
        for (AccompanyStatus application : unreadApplications) {
            application.setWatched(true);
        }
        accompanyStatusRepository.saveAll(unreadApplications);
    }
    /**
     * 동행 신청자 목록 조회 (PENDING 상태)
     * 기존 AccompanyStatusRepository 활용
     */
    public List<UserResponse> getApplicantsByAccompanyId(Long accompanyId) {
        List<Object[]> pendingApplicationsData = accompanyStatusRepository.findByAccompanyIdAndStatusWithUserAndTags(accompanyId, ApplicationStatus.PENDING);

        return pendingApplicationsData.stream()
                .map(data -> {
                    AccompanyStatus status = (AccompanyStatus) data[0];
                    String profileImage = (String) data[1]; // Get profileImage from Object[]
                    User user = status.getUser();
                    return new UserResponse(user.getUserId(), user.getNickname(), user.getGender(), user.getAge(), user.getTags(), profileImage);
                })
                .collect(Collectors.toList());
    }

    /**
     * 동행 참가자 목록 조회 (ACCEPTED 상태 + 호스트)
     */
    public List<UserResponse> getParticipantsByAccompanyId(Long accompanyId) {
        Optional<Accompany> accompanyOpt = accompanyRepository.findByIdWithDetails(accompanyId);
        if (accompanyOpt.isEmpty()) {
            return new ArrayList<>();
        }

        Accompany accompany = accompanyOpt.get();
        List<UserResponse> participants = new ArrayList<>();

        if (accompany.getHost() != null) {
            // Initialize host's tags before creating UserResponse
            org.hibernate.Hibernate.initialize(accompany.getHost().getTags());
            participants.add(new UserResponse(accompany.getHost()));
        }

        // Use the method that fetches user and tags for accepted applications
        List<Object[]> acceptedApplicationsData = accompanyStatusRepository.findByAccompanyIdAndStatusWithUserAndTags(accompanyId, ApplicationStatus.ACCEPTED);

        List<UserResponse> acceptedUsers = acceptedApplicationsData.stream()
                .map(data -> {
                    AccompanyStatus status = (AccompanyStatus) data[0];
                    String profileImage = (String) data[1]; // Get profileImage from Object[]
                    User user = status.getUser();
                    return new UserResponse(user.getUserId(), user.getNickname(), user.getGender(), user.getAge(), user.getTags(), profileImage);
                })
                .collect(Collectors.toList());

        participants.addAll(acceptedUsers);

        return participants;
    }
}