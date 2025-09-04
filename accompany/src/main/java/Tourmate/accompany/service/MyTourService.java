package Tourmate.accompany.service;

import Tourmate.accompany.domain.*;
import Tourmate.accompany.dto.*;
import Tourmate.accompany.repository.MyTourFavoriteRepository;
import Tourmate.accompany.repository.MyTourRepository;
import Tourmate.accompany.repository.TravelScheduleRepository;
import Tourmate.accompany.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@Service
@Transactional
public class MyTourService {

    @PersistenceContext
    private EntityManager em;

    private final UserRepository userRepository;
    private final MyTourRepository myTourRepository;
    private final TravelScheduleRepository travelScheduleRepository;
    private final MyTourFavoriteRepository myTourFavoriteRepository;

    public MyTourService(MyTourRepository myTourRepository, UserRepository userRepository, TravelScheduleRepository travelScheduleRepository, MyTourFavoriteRepository myTourFavoriteRepository) {
        this.myTourRepository = myTourRepository;
        this.userRepository = userRepository;
        this.travelScheduleRepository = travelScheduleRepository;
        this.myTourFavoriteRepository = myTourFavoriteRepository; // 주입
    }

    // 👈 RestTemplate을 멤버 변수로 선언하여 매번 생성하지 않고 재사용합니다.
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${tour.api.key}")
    private String serviceKey;


    // 👈 반복되는 API 호출 로직을 하나의 private 메서드로 추출합니다.

    // 🔹 RestTemplate.execute() 기반 API 호출
    private String callTourApi(String baseUrl, Map<String, String> queryParams) {
        try {
            // 🔹 서비스키는 안전하게 인코딩
            String encodedKey = URLEncoder.encode(serviceKey, StandardCharsets.UTF_8);

            // 🔹 쿼리 파라미터 문자열 생성
            StringBuilder queryBuilder = new StringBuilder();
            queryBuilder.append("serviceKey=").append(encodedKey);

            for (Map.Entry<String, String> entry : queryParams.entrySet()) {
                queryBuilder.append("&")
                        .append(entry.getKey())
                        .append("=")
                        .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
            }

            // 🔹 최종 URI 생성
            String uriString = baseUrl + "?" + queryBuilder.toString();
            URI uri = URI.create(uriString);

            System.out.println("Calling API URL: " + uri);

            // 🔹 RestTemplate.execute()로 호출
            return restTemplate.execute(
                    uri,
                    HttpMethod.GET,
                    request -> request.getHeaders().set("User-Agent", "Mozilla/5.0"),
                    response -> new String(response.getBody().readAllBytes(), StandardCharsets.UTF_8)
            );

        } catch (Exception e) {
            throw new RuntimeException("Tour API 호출 실패", e);
        }
    }
    // 시도 지역 코드 조회 1 : 광역자치단체 정보 반환
    public String getAllArea() {
        String baseUrl = "https://apis.data.go.kr/B551011/KorService2/areaCode2";
        Map<String, String> params = Map.of(
                "numOfRows", "17",
                "MobileOS", "ETC",
                "MobileApp", "TourMate",
                "_type", "json"
        );
        return callTourApi(baseUrl, params);
    }

    // 시도 지역 코드 조회 2 : 광역자치단체 코드를 받아 기초자치단체 정보 반환
    public String getAreaByCode(Long areaCode) {
        String baseUrl = "https://apis.data.go.kr/B551011/KorService2/areaCode2";
        Map<String, String> params = Map.of(
                "numOfRows", "100",
                "MobileOS", "ETC",
                "MobileApp", "TourMate",
                "_type", "json",
                "areaCode", areaCode.toString()
        );
        return callTourApi(baseUrl, params);
    }

    // 지역 기반 관광 정보 조회: 특정 지역코드
    public String getTourInfoByArea(Long areaCode, Long sigunguCode) {
        String baseUrl = "https://apis.data.go.kr/B551011/KorService2/areaBasedList2";
        Map<String, String> params = Map.of(
                "numOfRows", "1000",
                "pageNo", "1",
                "MobileOS", "ETC",
                "MobileApp", "TourMate",
                "_type", "json",
                "areaCode", areaCode.toString(),
                "sigunguCode", sigunguCode.toString()
        );
        return callTourApi(baseUrl, params);
    }

    // 공통정보 조회: 타입별 공통정보
    public String getDetailInfo1(Long contentId) {
        String baseUrl = "https://apis.data.go.kr/B551011/KorService2/detailCommon2";
        Map<String, String> params = Map.of(
                "numOfRows", "1000",
                "pageNo", "1",
                "MobileOS", "ETC",
                "MobileApp", "TourMate",
                "_type", "json",
                "contentId", contentId.toString()
        );
        return callTourApi(baseUrl, params);
    }

    // 소개정보 조회: 타입별 공통정보
    public String getDetailInfo2(Long contentId, Long contentTypeId) {
        String baseUrl = "https://apis.data.go.kr/B551011/KorService2/detailIntro2";
        Map<String, String> params = Map.of(
                "numOfRows", "1000",
                "pageNo", "1",
                "MobileOS", "ETC",
                "MobileApp", "TourMate",
                "_type", "json",
                "contentId", contentId.toString(),
                "contentTypeId", contentTypeId.toString()
        );
        return callTourApi(baseUrl, params);
    }


    // 전체 내 여행 목록
    @Transactional(readOnly = true)
    public List<MyTourDetailDto> getTourDetailsByUserId(Long userId) {
        em.clear();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저가 존재하지 않습니다."));

        List<MyTour> tours = myTourRepository.findToursByOwnerOrParticipant(user);

        // userId로 직접 조회하도록 변경
        System.out.println("즐겨찾기 데이터 조회 - userId: " + userId);

        Set<Long> favoriteTourIds = myTourFavoriteRepository.findFavoriteTourIdsByUserId(userId);
        System.out.println("조회된 즐겨찾기 투어 ID들: " + favoriteTourIds);

        return tours.stream()
                .map(tour -> {
                    boolean isFavorite = favoriteTourIds.contains(tour.getId());
                    System.out.println("투어 " + tour.getId() + " 즐겨찾기 상태: " + isFavorite);
                    return new MyTourDetailDto(tour, isFavorite);
                })
                .collect(Collectors.toList());
    }

    // 즐겨찾기 삭제/추가 버튼
    @Transactional
    public boolean toggleTourFavorite(Long userId, Long tourId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저가 존재하지 않습니다."));
        MyTour tour = myTourRepository.findById(tourId)
                .orElseThrow(() -> new IllegalArgumentException("여행이 존재하지 않습니다."));

        boolean isOwner = tour.getOwner().getUserId().equals(userId);
        boolean isParticipant = tour.getParticipants().stream()
                .anyMatch(u -> u.getUserId().equals(userId));

        if (!isOwner && !isParticipant) {
            throw new IllegalStateException("즐겨찾기할 권한이 없습니다.");
        }

        Optional<MyTourFavorite> favorite = myTourFavoriteRepository.findByUserAndTourIds(userId, tourId);

        if (favorite.isPresent()) {
            myTourFavoriteRepository.delete(favorite.get());
            myTourFavoriteRepository.flush(); // 변경사항을 즉시 DB에 반영하도록 강제
            return false; // 즐겨찾기 해제됨
        } else {
            MyTourFavorite newFavorite = new MyTourFavorite(user, tour);
            myTourFavoriteRepository.saveAndFlush(newFavorite); // 저장과 동시에 즉시 DB에 반영
            return true; // 즐겨찾기 추가됨
        }
    }


    //동반자 조회
    @Transactional(readOnly = true)
    public List<CompanionResponseDto> getParticipants(Long tourId, Long requestingUserId) {
        // 1. ID로 여행(MyTour)을 찾습니다.
        MyTour myTour = myTourRepository.findById(tourId)
                .orElseThrow(() -> new IllegalArgumentException("여행이 존재하지 않습니다."));

        // 2. 전체 참여자 목록에서 요청한 사용자(본인)를 포함하여 DTO로 변환하여 반환합니다.
        return myTour.getParticipants().stream()
                .map(CompanionResponseDto::new)
                .collect(Collectors.toList());
    }


    //동반자 추가
    @Transactional
    public void addParticipants(Long id, Long userId) {
        MyTour myTour = myTourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("여행이 존재하지 않습니다."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저가 존재하지 않습니다."));

        myTour.getParticipants().add(user);
        myTourRepository.save(myTour);
    }

    //동반자 삭제
    @Transactional
    public void deleteParticipants(Long id, Long userId) {
        MyTour myTour = myTourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("여행이 존재하지 않습니다."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저가 존재하지 않습니다."));

        myTour.getParticipants().remove(user);
        myTourRepository.save(myTour);
    }

    //여행 생성
    @Transactional
    public MyTourDetailResponse createTour(MyTourCreatedRequest newTour) {
        User owner = userRepository.findById(newTour.getOwnerId())
                .orElseThrow(() -> new IllegalArgumentException("유저가 존재하지 않습니다."));

        MyTour myTour = new MyTour();
        myTour.setOwner(owner);
        myTour.setTitle(newTour.getTitle());
        myTour.setPeriodType(newTour.getPeriodType());

        if (newTour.getPeriodType() == 1) {
            myTour.setStartDate(newTour.getStartDate());
            myTour.setEndDate(newTour.getEndDate());
            myTour.setNightCount(null);
            myTour.setDayCount(null);
        } else {
            myTour.setNightCount(newTour.getNightCount());
            myTour.setDayCount(newTour.getDayCount());
            myTour.setStartDate(null);
            myTour.setEndDate(null);
        }

        // ✅ Region & Sigungu 매핑
        if (newTour.getRegions() != null) {
            for (MyTourCreatedRequest.RegionDTO r : newTour.getRegions()) {
                Region region = new Region();
                region.setAreaCode(r.getAreaCode());
                region.setAreaName(r.getAreaName());
                region.setTour(myTour);

                if (r.getSigungu() != null) {
                    for (MyTourCreatedRequest.RegionDTO.SigunguDTO s : r.getSigungu()) {
                        Sigungu sigungu = new Sigungu();
                        sigungu.setCode(s.getCode());
                        sigungu.setName(s.getName());
                        sigungu.setRegion(region);
                        region.getSigunguList().add(sigungu);
                    }
                }

                myTour.getRegions().add(region);
            }
        }

        // 여행에 소유자를 멤버로 추가
        myTour.getParticipants().add(owner);


        MyTour saved = myTourRepository.save(myTour);

        myTourRepository.flush();

        return new MyTourDetailResponse(saved);
    }

    //여행 일정 상세 조회
    @Transactional(readOnly = true)
    public MyTourDetailResponse getTourDetail(Long id) {
        MyTour myTour = myTourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 여행이 존재하지 않습니다. ID=" + id));

        return new MyTourDetailResponse(myTour);
    }


    //여행 스케줄 수정
    @Transactional
    public MyTourDetailResponse updateScheduleAndReturnTour(Long scheduleId, ScheduleCreateRequest request) {
        TravelSchedule schedule = travelScheduleRepository.findById(scheduleId)
                .orElseThrow(() -> new IllegalArgumentException("해당 스케줄을 찾을 수 없습니다. id=" + scheduleId));

        // 1. 업데이트 전, 기존의 날짜/요일 정보를 미리 보관합니다.
        String originalDayDescription = schedule.getDayDescription();
        LocalDate originalDate = schedule.getDate();

        // 2. DTO의 내용으로 스케줄의 다른 정보들을 업데이트합니다.
        schedule.update(request);

        // 3. (핵심) 요청에 날짜/요일 정보가 없었다면, 보관해둔 원래 값으로 복원합니다.
        MyTour myTour = schedule.getTravel();
        if (myTour.getPeriodType() == 2) { // 기간 기반 여행
            if (request.getDayDescription() == null) {
                schedule.setDayDescription(originalDayDescription);
            }
        } else { // 날짜 기반 여행
            if (request.getDate() == null) {
                schedule.setDate(originalDate);
            }
        }

        myTour.getSchedules().size(); // Lazy 초기화
        return new MyTourDetailResponse(myTour);
    }

    //여행 일정 수정
    @Transactional
    public MyTourDetailResponse updateTour(Long id, MyTourCreatedRequest updateRequest) {
        MyTour myTour = myTourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("수정할 여행이 존재하지 않습니다. ID: " + id));


        Map<Long, String> originalDayDescriptions = myTour.getSchedules().stream()
                .filter(s -> s.getId() != null && s.getDayDescription() != null)
                .collect(Collectors.toMap(TravelSchedule::getId, TravelSchedule::getDayDescription));

        List<TravelSchedule> originalSchedules = new ArrayList<>(myTour.getSchedules());

        // 날짜 기반 여행이고, 시작일이 변경되었는지 확인하고 스케줄 날짜를 조정합니다.
        if (myTour.getPeriodType() == 1 && updateRequest.getStartDate() != null && !myTour.getStartDate().equals(updateRequest.getStartDate())) {
            LocalDate oldStartDate = myTour.getStartDate();
            LocalDate newStartDate = updateRequest.getStartDate();
            long daysToAdd = java.time.temporal.ChronoUnit.DAYS.between(oldStartDate, newStartDate);

            for (TravelSchedule schedule : originalSchedules) {
                if (schedule.getDate() != null) {
                    schedule.setDate(schedule.getDate().plusDays(daysToAdd));
                }
            }
            originalSchedules.forEach(s -> System.out.println("  Schedule ID: " + s.getId() + ", NEW Date: " + s.getDate() + ", DayDesc: " + s.getDayDescription() + ", Title: " + s.getTitle()));
        }

        // 여행의 제목, 기간 등 기본 정보를 업데이트합니다。
        myTour.setTitle(updateRequest.getTitle());
        myTour.setPeriodType(updateRequest.getPeriodType());
        myTour.setStartDate(updateRequest.getStartDate());
        myTour.setEndDate(updateRequest.getEndDate());
        myTour.setNightCount(updateRequest.getNightCount());
        myTour.setDayCount(updateRequest.getDayCount());

        updateRegions(myTour, updateRequest.getRegions());


        // --- 3. (핵심 로직) 유효한 스케줄만 필터링하고, 나머지는 삭제합니다. ---
        List<TravelSchedule> schedulesToKeep = new ArrayList<>();
        List<TravelSchedule> schedulesToDelete = new ArrayList<>();

        final Integer newDayCount = myTour.getDayCount();
        final LocalDate newStartDate = myTour.getStartDate();
        final LocalDate newEndDate = myTour.getEndDate();

        for (TravelSchedule schedule : originalSchedules) {
            boolean isScheduleValid = false;

            if (myTour.getPeriodType() == 2) { // 기간 기반 여행
                if (schedule.getDayDescription() != null) {
                    try {
                        // "Day 1" 같은 문자열에서 숫자 1을 추출
                        int dayNumber = Integer.parseInt(schedule.getDayDescription().replaceAll("[^0-9]", ""));
                        if (dayNumber > 0 && dayNumber <= newDayCount) {
                            isScheduleValid = true;
                        }
                    } catch (NumberFormatException e) {
                        // dayDescription 형식이 잘못된 경우 유효하지 않음
                        isScheduleValid = false;
                    }
                }
            } else { // 날짜 기반 여행
                if (schedule.getDate() != null) {
                    // 스케줄의 날짜가 새로운 시작일과 종료일 사이에 있는지 확인
                    if (!schedule.getDate().isBefore(newStartDate) && !schedule.getDate().isAfter(newEndDate)) {
                        isScheduleValid = true;
                    }
                }
            }

            if (isScheduleValid) {
                schedulesToKeep.add(schedule); // 유효한 스케줄은 유지
            } else {
                schedulesToDelete.add(schedule); // 유효하지 않은 스케줄은 삭제 목록에 추가
            }
        }

        // --- 4. 삭제 목록에 있는 스케줄을 DB에서 실제로 삭제합니다. ---
        if (!schedulesToDelete.isEmpty()) {
            System.out.println("Deleting " + schedulesToDelete.size() + " out-of-bounds schedules.");
            travelScheduleRepository.deleteAll(schedulesToDelete);
        }

        // --- 5. MyTour의 스케줄 목록을 유효한 스케줄만으로 갱신합니다. ---
        myTour.getSchedules().clear();
        myTour.getSchedules().addAll(schedulesToKeep);

        for (TravelSchedule keptSchedule : myTour.getSchedules()) {
            if (keptSchedule.getDayDescription() == null) {
                String restoredDayDesc = originalDayDescriptions.get(keptSchedule.getId());
                if (restoredDayDesc != null) {
                    keptSchedule.setDayDescription(restoredDayDesc);
                    System.out.println("Restored dayDescription for schedule ID: " + keptSchedule.getId() + " to " + restoredDayDesc);
                }
            }
        }

        em.flush();
        // @Transactional에 의해 모든 변경사항이 커밋 시점에 DB에 반영됩니다.
        return new MyTourDetailResponse(myTour);
    }

    // Region 목록을 업데이트하는 별도의 헬퍼 메소드
    private void updateRegions(MyTour myTour, List<MyTourCreatedRequest.RegionDTO> regionDTOs) {
        // 1. 기존 Region 목록을 모두 지웁니다.
        // orphanRemoval = true 설정 덕분에 DB에서도 관련 Region들이 삭제됩니다.
        myTour.getRegions().clear();

        // 2. DTO에 있는 새로운 Region 목록을 다시 추가합니다.
        if (regionDTOs != null) {
            for (MyTourCreatedRequest.RegionDTO regionDTO : regionDTOs) {
                // 새로운 Region 엔티티를 생성합니다.
                Region newRegion = new Region();
                newRegion.setAreaCode(regionDTO.getAreaCode());
                newRegion.setAreaName(regionDTO.getAreaName());
                newRegion.setTour(myTour); // 부모-자식 관계 설정

                // 해당 Region의 Sigungu 목록도 동일한 방식으로 업데이트합니다.
                // (updateSigungus 또한 "전체 삭제 후 새로 추가" 방식으로 구현하는 것이 가장 좋습니다.)
                updateSigungus(newRegion, regionDTO.getSigungu());

                // 부모의 컬렉션에 새로 만든 Region을 추가합니다.
                myTour.getRegions().add(newRegion);
            }
        }
    }

    // Sigungu 목록을 업데이트하는 별도의 헬퍼 메소드
    private void updateSigungus(Region region, List<MyTourCreatedRequest.RegionDTO.SigunguDTO> sigunguDTOs) {
        // 1. 기존 Sigungu 목록을 Map으로 변환 (Key: Sigungu의 code)
        //    null인 code 값을 가진 엔티티는 필터링하여 에러 방지
        Map<Long, Sigungu> existingSigunguMap = region.getSigunguList().stream()
                .filter(s -> s.getCode() != null)
                .collect(Collectors.toMap(Sigungu::getCode, sigungu -> sigungu, (s1, s2) -> s1)); // 중복 키 발생 시 기존 값 유지

        // DTO가 null이면 모든 자식 Sigungu를 삭제
        if (sigunguDTOs == null) {
            region.getSigunguList().clear();
            return;
        }

        // 2. 새로운 Sigungu 코드 목록
        Set<Long> newSigunguCodes = sigunguDTOs.stream()
                .map(MyTourCreatedRequest.RegionDTO.SigunguDTO::getCode)
                .collect(Collectors.toSet());

        // 3. 삭제할 Sigungu 찾기 (Iterator를 사용하여 안전하게 삭제)
        region.getSigunguList().removeIf(
                existingSigungu -> existingSigungu.getCode() != null && !newSigunguCodes.contains(existingSigungu.getCode())
        );

        // 4. 추가하거나 업데이트할 Sigungu 처리
        for (MyTourCreatedRequest.RegionDTO.SigunguDTO sggDTO : sigunguDTOs) {
            Sigungu sigungu = existingSigunguMap.get(sggDTO.getCode());

            if (sigungu == null) {
                // 새로운 Sigungu인 경우
                sigungu = new Sigungu();
                sigungu.setCode(sggDTO.getCode());
                sigungu.setRegion(region); // 부모-자식 관계 설정
                region.getSigunguList().add(sigungu);
            }
            // Sigungu 이름은 항상 최신 정보로 업데이트
            sigungu.setName(sggDTO.getName());
        }
    }


    //여행 스케줄 삭제
    @Transactional
    public void deleteTour(Long id) {
        MyTour target = myTourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("투어가 존재하지 않습니다."));
        System.out.println("Attempting to delete tour with ID: " + id);
        myTourRepository.delete(target);
        System.out.println("Successfully attempted to delete tour with ID: " + id);
    }

    // 간략 정보 조회 (User 찾는 로직 추가)
    @Transactional(readOnly = true)
    public List<MyTourBriefResponse> getMyToursBrief(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저가 존재하지 않습니다."));
        List<MyTour> myTours = myTourRepository.findByOwner(user);
        return myTours.stream()
                .map(tour -> {
                    // Fetch participants for each tour
                    // Ensure participants are loaded (might be lazy-loaded)
                    tour.getParticipants().size(); // Force initialization if lazy-loaded

                    List<UserResponse> members = tour.getParticipants().stream()
                            .map(UserResponse::new) // Convert User to UserResponse
                            .collect(Collectors.toList());

                    return new MyTourBriefResponse(tour.getId(), tour.getTitle(), tour.getStartDate(), tour.getEndDate(), members);
                })
                .collect(Collectors.toList());
    }
}