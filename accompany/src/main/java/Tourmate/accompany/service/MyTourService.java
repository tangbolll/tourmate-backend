package Tourmate.accompany.service;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.Region;
import Tourmate.accompany.domain.Sigungu;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.MyTourBriefResponse;
import Tourmate.accompany.dto.MyTourCreatedRequest;
import Tourmate.accompany.dto.MyTourDetailResponse;
import Tourmate.accompany.dto.RegionDTO;
import Tourmate.accompany.repository.MyTourRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class MyTourService {

    private final UserRepository userRepository;
    private final MyTourRepository myTourRepository;

    public MyTourService(MyTourRepository myTourRepository, UserRepository userRepository) {
        this.myTourRepository = myTourRepository;
        this.userRepository = userRepository;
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

    //여행 스케줄 생성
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

        MyTour saved = myTourRepository.save(myTour);
        return new MyTourDetailResponse(saved);
    }

    //여행 스케줄 조회
    @Transactional(readOnly = true)
    public MyTourDetailResponse getTourById(Long id) { // 1. 반환 타입을 DTO로 변경

        // 2. Repository를 통해 ID로 MyTour 엔티티를 찾습니다.
        MyTour myTour = myTourRepository.findById(id)
                // 3. 만약 해당 ID의 Tour가 없으면 예외를 발생시킵니다.
                .orElseThrow(() -> new IllegalArgumentException("해당 여행을 찾을 수 없습니다. id=" + id));

        // 4. 찾은 MyTour 엔티티를 MyTourDetailResponse DTO로 변환하여 반환합니다.
        return new MyTourDetailResponse(myTour);
    }

    //여행 스케줄 수정
    @Transactional
    public MyTourDetailResponse updateTour(Long id, MyTourCreatedRequest updateTour) {
        MyTour myTour = myTourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("스케줄이 존재하지 않습니다."));

        // 1️⃣ Title 업데이트
        if (updateTour.getTitle() != null && !updateTour.getTitle().isEmpty()) {
            myTour.setTitle(updateTour.getTitle());
        }

        // 2️⃣ PeriodType 및 날짜/기간 업데이트
        if (updateTour.getPeriodType() != null) {
            myTour.setPeriodType(updateTour.getPeriodType());
            if (updateTour.getPeriodType() == 1) { // 날짜 기반
                myTour.setStartDate(updateTour.getStartDate());
                myTour.setEndDate(updateTour.getEndDate());
                myTour.setNightCount(null);
                myTour.setDayCount(null);
            } else { // 기간 기반
                myTour.setNightCount(updateTour.getNightCount());
                myTour.setDayCount(updateTour.getDayCount());
                myTour.setStartDate(null);
                myTour.setEndDate(null);
            }
        }

        // 3️⃣ Regions 업데이트
        if (updateTour.getRegions() != null && !updateTour.getRegions().isEmpty()) {
            // 기존 regions 제거
            myTour.getRegions().clear();

            for (MyTourCreatedRequest.RegionDTO regionDTO : updateTour.getRegions()) {
                Region region = new Region();
                region.setAreaCode(regionDTO.getAreaCode());
                region.setAreaName(regionDTO.getAreaName());
                region.setTour(myTour); // 🔑 FK 설정

                if (regionDTO.getSigungu() != null) {
                    for (MyTourCreatedRequest.RegionDTO.SigunguDTO sggDTO : regionDTO.getSigungu()) {
                        Sigungu sigungu = new Sigungu();
                        sigungu.setCode(sggDTO.getKey());
                        sigungu.setName(sggDTO.getName());
                        sigungu.setRegion(region); // 🔑 FK 설정
                        region.getSigunguList().add(sigungu);
                    }
                }

                myTour.getRegions().add(region);
            }
        }

        // 4️⃣ @Transactional 덕분에 변경 사항은 자동 저장
        return new MyTourDetailResponse(myTour);
    }


    //여행 스케줄 삭제
    @Transactional
    public void deleteTour(Long id) {
        MyTour target = myTourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("투어가 존재하지 않습니다."));
        myTourRepository.delete(target);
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