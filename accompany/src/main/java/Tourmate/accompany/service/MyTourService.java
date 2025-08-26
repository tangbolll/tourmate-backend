package Tourmate.accompany.service;

import Tourmate.accompany.domain.*;
import Tourmate.accompany.dto.*;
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
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class MyTourService {

    private final UserRepository userRepository;
    private final MyTourRepository myTourRepository;
    private final TravelScheduleRepository travelScheduleRepository;

    public MyTourService(MyTourRepository myTourRepository, UserRepository userRepository, TravelScheduleRepository travelScheduleRepository) {
        this.myTourRepository = myTourRepository;
        this.userRepository = userRepository;
        this.travelScheduleRepository = travelScheduleRepository;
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


    //전체 내 여행 목록
    @Transactional(readOnly = true)
    public List<MyTourDetailResponse> getTourDetailsByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저가 존재하지 않습니다."));
        List<MyTour> tours = myTourRepository.findByOwner(user);
        return tours.stream()
                .map(MyTourDetailResponse::new)
                .collect(Collectors.toList());
    }

    //즐겨찾기 삭제, 추가 버튼
    @Transactional
    public void toggleTourFavorite(Long userId, Long tourId) {
        MyTour tour = myTourRepository.findById(tourId)
                .orElseThrow(() -> new IllegalArgumentException("ID에 해당하는 여행이 없습니다: " + tourId));

        if (!tour.getOwner().getUserId().equals(userId)) {
            // AccessDeniedException 대신 다른 예외 사용
            throw new IllegalStateException("이 여행을 수정할 권한이 없습니다.");
        }
        tour.setIsFavorite(!tour.getIsFavorite());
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
    }

    //동반자 삭제
    @Transactional
    public void deleteParticipants(Long id, Long userId) {
        MyTour myTour = myTourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("여행이 존재하지 않습니다."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저가 존재하지 않습니다."));

        myTour.getParticipants().remove(user);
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
                        sigungu.setCode(s.getKey());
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
    //여행 스케줄 조회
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

        // 기존 schedule 객체 자체를 수정
        schedule.update(request);

        MyTour myTour = schedule.getTravel();
        myTour.getSchedules().size(); // Lazy 초기화

        return new MyTourDetailResponse(myTour); // 기존 컬렉션 그대로 DTO 변환
    }

    //여행 일정 수정
    @Transactional
    public MyTourDetailResponse updateTour(Long id, MyTourCreatedRequest updateRequest) {
        // 1. DB에서 기존 MyTour 엔티티를 찾아옵니다. (영속성 컨텍스트에 의해 관리 시작)
        MyTour myTour = myTourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("수정할 여행이 존재하지 않습니다. ID: " + id));

        // 2. 제목, 기간 등 간단한 필드를 업데이트합니다.
        myTour.setTitle(updateRequest.getTitle());
        myTour.setPeriodType(updateRequest.getPeriodType());
        if (updateRequest.getPeriodType() == 1) { // 날짜 기반
            myTour.setStartDate(updateRequest.getStartDate());
            myTour.setEndDate(updateRequest.getEndDate());
            myTour.setNightCount(null);
            myTour.setDayCount(null);
        } else { // 기간 기반
            myTour.setNightCount(updateRequest.getNightCount());
            myTour.setDayCount(updateRequest.getDayCount());
            myTour.setStartDate(null);
            myTour.setEndDate(null);
        }

        // 3. Region 및 Sigungu 목록을 '비교 후 처리' 방식으로 업데이트합니다.
        updateRegions(myTour, updateRequest.getRegions());

        // 4. 스케줄 초기화 (Lazy Loading 문제 방지)
        myTour.getSchedules().size();
        // @Transactional 어노테이션 덕분에 메소드가 끝날 때 변경된 myTour이 자동으로 DB에 저장(update)됩니다.
        return new MyTourDetailResponse(myTour);
    }

    // Region 목록을 업데이트하는 별도의 헬퍼 메소드
    private void updateRegions(MyTour myTour, List<MyTourCreatedRequest.RegionDTO> regionDTOs) {
        // 기존 Region 목록을 쉽게 찾기 위해 Map으로 변환 (Key: areaCode, Value: Region 엔티티)
        Map<Long, Region> existingRegionsMap = myTour.getRegions().stream()
                .collect(Collectors.toMap(Region::getAreaCode, region -> region));

        // DTO에 있는 새로운 Region 코드 목록
        Set<Long> newRegionAreaCodes = regionDTOs.stream()
                .map(MyTourCreatedRequest.RegionDTO::getAreaCode)
                .collect(Collectors.toSet());

        // 4. 삭제할 Region 찾기: 기존 목록에는 있지만 새 목록에는 없는 Region을 제거
        List<Region> regionsToRemove = new ArrayList<>();
        for (Region existingRegion : myTour.getRegions()) {
            if (!newRegionAreaCodes.contains(existingRegion.getAreaCode())) {
                regionsToRemove.add(existingRegion);
            }
        }
        myTour.getRegions().removeAll(regionsToRemove); // orphanRemoval=true에 의해 DB에서도 삭제됨

        // 5. 추가하거나 업데이트할 Region 처리
        for (MyTourCreatedRequest.RegionDTO regionDTO : regionDTOs) {
            Region region = existingRegionsMap.get(regionDTO.getAreaCode());

            if (region == null) {
                // 새로운 Region인 경우: 새로 만들어서 MyTour에 추가
                region = new Region();
                region.setAreaCode(regionDTO.getAreaCode());
                region.setTour(myTour);
                myTour.getRegions().add(region);
            }
            // Region 이름 업데이트
            region.setAreaName(regionDTO.getAreaName());

            // 해당 Region의 Sigungu 목록도 동일한 방식으로 업데이트
            updateSigungus(region, regionDTO.getSigungu());
        }
    }

    // Sigungu 목록을 업데이트하는 별도의 헬퍼 메소드
    private void updateSigungus(Region region, List<MyTourCreatedRequest.RegionDTO.SigunguDTO> sigunguDTOs) {
        Map<Long, Sigungu> existingSigunguMap = region.getSigunguList().stream()
                .collect(Collectors.toMap(Sigungu::getCode, sigungu -> sigungu));

        Set<Long> newSigunguCodes = sigunguDTOs.stream()
                .map(MyTourCreatedRequest.RegionDTO.SigunguDTO::getKey)
                .collect(Collectors.toSet());

        // 삭제할 Sigungu 찾기
        List<Sigungu> sigungusToRemove = new ArrayList<>();
        for (Sigungu existingSigungu : region.getSigunguList()) {
            if (!newSigunguCodes.contains(existingSigungu.getCode())) {
                sigungusToRemove.add(existingSigungu);
            }
        }
        region.getSigunguList().removeAll(sigungusToRemove);

        // 추가하거나 업데이트할 Sigungu 처리
        for (MyTourCreatedRequest.RegionDTO.SigunguDTO sggDTO : sigunguDTOs) {
            Sigungu sigungu = existingSigunguMap.get(sggDTO.getKey());

            if (sigungu == null) {
                // 새로운 Sigungu
                sigungu = new Sigungu();
                sigungu.setCode(sggDTO.getKey());
                sigungu.setRegion(region);
                region.getSigunguList().add(sigungu);
            }
            // Sigungu 이름 업데이트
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
                .map(tour -> new MyTourBriefResponse(tour.getId(), tour.getTitle(), tour.getStartDate(), tour.getEndDate()))
                .collect(Collectors.toList());
    }
}