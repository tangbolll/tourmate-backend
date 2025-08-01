package Tourmate.accompany.service;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.TravelSchedule;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.MyTourBriefResponse;
import Tourmate.accompany.dto.MyTourCreatedRequest;
import Tourmate.accompany.dto.MyTourDetailResponse;
import Tourmate.accompany.dto.ScheduleCreateRequest;
import Tourmate.accompany.repository.MyTourRepository;
import Tourmate.accompany.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.util.List;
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

    @Value("${tour.api.key}")
    private String serviceKey;

    // 시도 지역 코드 조회 1 : 광역자치단체 정보 반환
    public String getAllArea() {
        String url = "http://apis.data.go.kr/B551011/KorService2/areaCode2"
                + "?serviceKey=" + serviceKey
                + "&numOfRows=17"
                //+ "&pageNo=1"
                + "&MobileOS=ETC"
                + "&MobileApp=TourMate"
                + "&_type=json";
        URI uri = null;
        try {
            uri = new URI(url);
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
        RestTemplate restTemplate = new RestTemplate();
        String jsonString = restTemplate.getForObject(uri, String.class);
        return restTemplate.getForObject(uri, String.class);
    }

    // 시도 지역 코드 조회 2 : 광역자치단체 코드를 받아 기초자치단체 정보 반환
    public String getAreaByCode(Long areaCode) {
        String url = "http://apis.data.go.kr/B551011/KorService2/areaCode2"
                + "?serviceKey=" + serviceKey
                + "&numOfRows=100" //최대한 크게 만들어둠!
                //+ "&pageNo=1"
                + "&MobileOS=ETC"
                + "&MobileApp=TourMate"
                + "&_type=json"
                + "&areaCode=" + areaCode;
        URI uri = null;
        try {
            uri = new URI(url);
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
        RestTemplate restTemplate = new RestTemplate();
        String jsonString = restTemplate.getForObject(uri, String.class);
        return restTemplate.getForObject(uri, String.class);
    }

    // 지역 기반 관광 정보 조회: 특정 지역코드
    public String getTourInfoByArea(Long areaCode, Long sigunguCode) {
        String url = "http://apis.data.go.kr/B551011/KorService2/areaBasedList2"
                + "?serviceKey=" + serviceKey
                + "&numOfRows=1000"
                + "&pageNo=1"
                + "&MobileOS=ETC"
                + "&MobileApp=TourMate"
                + "&_type=json"
                + "&areaCode=" + areaCode
                + "&sigunguCode=" + sigunguCode;
        URI uri = null;
        try {
            uri = new URI(url);
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
        RestTemplate restTemplate = new RestTemplate();
        String jsonString = restTemplate.getForObject(uri, String.class);
        return restTemplate.getForObject(uri, String.class);
    }

    //전체 내 여행 목록
    public List<MyTourDetailResponse> getTourDetailsByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저가 존재하지 않습니다."));
        List<MyTour> tours = myTourRepository.findByOwner(user);
        return tours.stream()
                .map(MyTourDetailResponse::new) // 생성자 방식으로 DTO 매핑
                .collect(Collectors.toList());
    }


    //즐겨찾기 삭제, 추가 버튼
    public List<Long> toggleTourFavorite(Long userId, Long likeId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저가 존재하지 않습니다."));

        List<Long> tourIds = user.getFavoriteTourId();
        if (tourIds.contains(likeId)) {
            tourIds.remove(likeId);
        } else {
            tourIds.add(likeId);
        }
        return tourIds;
    }

    //동반자 추가, 삭제 등
    public void addParticipants(Long id, Long userId) {
        MyTour myTour = myTourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("여행이 존재하지 않습니다."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저가 존재하지 않습니다."));
        List<User> newParticipants = myTour.getParticipants();
        newParticipants.add(user);
        myTour.setParticipants(newParticipants);
    }

    public void deleteParticipants(Long id, Long userId) {
        MyTour myTour = myTourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("여행이 존재하지 않습니다."));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("유저가 존재하지 않습니다."));
        List<User> newParticipants = myTour.getParticipants();
        newParticipants.remove(user);
        myTour.setParticipants(newParticipants);
    }

    //여행 스케줄 생성, 조회, 수정, 삭제
    public MyTour createTour(MyTourCreatedRequest newTour) {
        MyTour myTour = new MyTour();

        User owner = userRepository.findById(newTour.getOwnerId())
                .orElseThrow(() -> new IllegalArgumentException("유저가 존재하지 않습니다."));

        myTour.setTitle(newTour.getTitle());
        myTour.setAreaCode(newTour.getAreaCode());
        myTour.setSigunguCode(newTour.getSigunguCode());
        myTour.setPeriodType(newTour.getPeriodType());

        if (newTour.getPeriodType() == 1) {
            myTour.setStartDate(newTour.getStartDate());
            myTour.setEndDate(newTour.getEndDate());

        } else {
            myTour.setNightCount(newTour.getNightCount());
            myTour.setDayCount(newTour.getDayCount());
        }

        return myTourRepository.save(myTour);
    }

    public Optional<MyTour> getTourById(Long id){
        return myTourRepository.findById(id);
    }

    public MyTour updateTour(Long id, MyTourCreatedRequest updateTour){
        MyTour myTour = myTourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("스케줄이 존재하지 않습니다."));

        myTour.setTitle(updateTour.getTitle());
        myTour.setAreaCode(updateTour.getAreaCode());
        myTour.setSigunguCode(updateTour.getSigunguCode());
        myTour.setPeriodType(updateTour.getPeriodType());

        if (updateTour.getPeriodType() == 1) {
            myTour.setStartDate(updateTour.getStartDate());
            myTour.setEndDate(updateTour.getEndDate());

        } else {
            myTour.setNightCount(updateTour.getNightCount());
            myTour.setDayCount(updateTour.getDayCount());
        }

        return myTourRepository.save(myTour);
    }

    public void deleteTour(Long id) {
        MyTour target=myTourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("투어가 존재하지 않습니다."));
        myTourRepository.delete(target);
    }

    public List<MyTourBriefResponse> getMyToursBrief(Long userId) {
        List<MyTour> myTours = myTourRepository.findByOwnerUserId(userId);
        return myTours.stream()
                .map(tour -> new MyTourBriefResponse(tour.getId(), tour.getStartDate(), tour.getEndDate()))
                .collect(Collectors.toList());
    }
}
