package Tourmate.accompany.service;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.AccompanyLike;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.AccompanyCreateRequest;
import Tourmate.accompany.dto.AccompanyDetailResponse;
import Tourmate.accompany.repository.AccompanyLikeRepository;
import Tourmate.accompany.repository.AccompanyRepository;
//import Tourmate.accompany.repository.MemoryAccompanyRepository;
import Tourmate.accompany.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.UUID;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.io.IOException;

import static java.util.Arrays.stream;

@Service
@Transactional
public class AccompanyService {
    private final AccompanyRepository accompanyRepository;
    private final UserRepository userRepository;
    private final AccompanyLikeRepository accompanyLikeRepository;

    public AccompanyService(AccompanyRepository accompanyRepository, UserRepository userRepository, AccompanyLikeRepository accompanyLikeRepository) {
        this.accompanyRepository = accompanyRepository;
        this.userRepository = userRepository;
        this.accompanyLikeRepository = accompanyLikeRepository;
    }

    public List<Accompany> getAllAccompanies() {
        return accompanyRepository.findAllWithDetails();
    }

    public Accompany save(Accompany accompany){
        return accompanyRepository.save(accompany);
    }

    // 동행 제목으로 검색
    public List<Accompany> searchByKeyword(String keyword) {
        return accompanyRepository.findByTitleLike(keyword);
    }

    // 동행 필터링

    public static boolean hasIntersection(Set<String> set1, List<String> list2) {
        return set1.stream().anyMatch(list2::contains);
    }

    // List<String>을 받는 오버로드된 메서드 추가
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

    // 내가 참여중인 동행
    public Set<Accompany> findParticipatingAccompanies(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            return user.getAccompanyList();
        } else {
            return Collections.emptySet();
        }
    }

    // 내가 신청한 동행
    public Set<Accompany> findApplyingAccompanies(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            return user.getApplyList();
        } else {
            return Collections.emptySet();
        }
    }


    // 특정 동행 세부화면
    public Optional<Accompany> getAccompanyById(Long id) {
        return accompanyRepository.findByIdWithDetails(id);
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

    // 동행 삭제
    public void deleteAccompany(Long id){
        Accompany target = accompanyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("동행이 존재하지 않습니다."));

        accompanyRepository.delete(target);

    }

   private Set<String> saveImages(List<MultipartFile> images) {
    Set<String> imageUrls = new HashSet<>();

    if (images == null || images.isEmpty()) {
        return imageUrls;
    }

    for (MultipartFile image : images) {
        try {
            // 파일 이름 생성
            String fileName = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();

            // 저장 경로 설정
            String uploadDir = "../uploads/images/";
            Path uploadPath = Paths.get(uploadDir);

            // 디렉토리가 없으면 생성
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // 파일 저장
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(image.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // 절대 경로 URL 생성
            // String serverBaseUrl = "http://192.168.35.218:8080"; // 본인 IP로 변경
            String imageUrl = "/uploads/images/" + fileName;
            imageUrls.add(imageUrl);

        } catch (IOException e) {
            throw new RuntimeException("이미지 저장 실패: " + e.getMessage());
        }
    }

    return imageUrls;
    }

    // 동행 생성
    public Accompany createAccompany(AccompanyCreateRequest request) {
        Accompany accompany = new Accompany();
        // # 백엔드 원래 코드
        // accompany.setHost(userRepository.findById(request.getUserId()));
        // accompany.setHost(
        //         userRepository.findById(request.getUserId())
        //                 .orElseThrow(() -> new IllegalArgumentException("해당 유저가 없습니다."))
        // );

        // 유저없이 test 할 때 쓴 코드
        // accompany.setHost(null); // 임시로 null 설정

        // 사용자 처리
        User host = userRepository.findById(request.getUserId())
            .orElseGet(() -> {
                User newUser = new User();
                newUser.setNickname("사용자" + request.getUserId());
                newUser.setGender("ALL");
                newUser.setRegistrationDate(LocalDateTime.now());
                return userRepository.save(newUser);
            });

        accompany.setHost(host);
        accompany.setTitle(request.getTitle());
        accompany.setLocation(request.getLocation());
        accompany.setMeetPlace(request.getMeetPlace());
        accompany.setTripStartDate(request.getTravelStartDate());
        accompany.setTripEndDate(request.getTravelEndDate());
        accompany.setRecStartDate(request.getRecStartDate());
        accompany.setRecEndDate(request.getRecEndDate());
        accompany.setIntro(request.getIntro());

        // 이미지 처리 (수정된 부분)
        Set<String> imageUrls = saveImages(request.getImages());
        accompany.setImageUrls(imageUrls);

        accompany.setGender(request.getGender());
        accompany.setAgeGroup(request.getAgeGroup());
        accompany.setCategory(request.getCategory());
        accompany.setTag(request.getTag());
        accompany.setMaxRecruit(request.getMaxRecruit());

        accompany.setPostDate(LocalDateTime.now());
        accompany.setUpdateDate(LocalDateTime.now());
        accompany.setViews(0);


        // // 채팅방 연결
        // ChatRoom chatRoom = new ChatRoom();
        // accompany.setChatRoom(chatRoom);

        return accompanyRepository.save(accompany);

    }

    // 좋아요 토글
    public boolean toggleLike(Long accompanyId, Long userId) {
        Accompany accompany = accompanyRepository.findById(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("Accompany not found"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Optional<AccompanyLike> existingLike = accompanyLikeRepository.findByUserAndAccompany(user, accompany);

        boolean isLiked;
        if (existingLike.isPresent()) {
            accompanyLikeRepository.delete(existingLike.get());
            accompany.setLikeCount(accompany.getLikeCount() - 1);
            isLiked = false;
        } else {
            AccompanyLike newLike = AccompanyLike.builder()
                    .user(user)
                    .accompany(accompany)
                    .build();
            accompanyLikeRepository.save(newLike);
            accompany.setLikeCount(accompany.getLikeCount() + 1);
            isLiked = true;
        }
        accompanyRepository.save(accompany); // 좋아요 수 업데이트
        return isLiked;
    }

    // 좋아요 상태 및 개수 조회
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
}