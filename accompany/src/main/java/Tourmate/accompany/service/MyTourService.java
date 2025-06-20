package Tourmate.accompany.service;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.TravelSchedule;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.MyTourCreatedRequest;
import Tourmate.accompany.dto.ScheduleCreateRequest;
import Tourmate.accompany.repository.MyTourRepository;
import Tourmate.accompany.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class MyTourService {

    private final UserRepository userRepository;
    private final MyTourRepository myTourRepository;

    public MyTourService(MyTourRepository myTourRepository, UserRepository userRepository) {
        this.myTourRepository = myTourRepository;
        this.userRepository = userRepository;
    }

    @Value("${tour.api.key}")
    private String serviceKey;
    // 시도 지역 코드 조회
    public String getAreaCode() {
        String url = "http://apis.data.go.kr/B551011/KorService2/areaCode2"
                + "?serviceKey=" + serviceKey
                + "&numOfRows=10"
                + "&pageNo=1"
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

    // 지역 기반 관광 정보 조회(전부 다)
    public String getTourInfoByArea() {
        String url = "http://apis.data.go.kr/B551011/KorService2/areaBasedList2"
                + "?serviceKey=" + serviceKey
                + "&numOfRows=10"
                + "&pageNo=1"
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

    //여행 스케줄 생성, 조회, 수정?, 삭제
    public MyTour createSchedule(MyTourCreatedRequest newTour) {
        MyTour myTour = new MyTour();

        User owner = userRepository.findById(newTour.getOwnerId())
                .orElseThrow(() -> new IllegalArgumentException("유저가 존재하지 않습니다."));

        myTour.setTitle(newTour.getTitle());
        myTour.setLocationName(newTour.getLocationName());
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

    public Optional<MyTour> getScheduleById(Long id){
        return myTourRepository.findById(id);
    }

    public void deleteSchedule(Long id) {
        MyTour target=myTourRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("스케쥴이 존재하지 않습니다."));
        myTourRepository.delete(target);
    }
}
