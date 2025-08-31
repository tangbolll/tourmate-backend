package Tourmate.accompany.controller;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.*;
import Tourmate.accompany.repository.MyTourRepository;
import Tourmate.accompany.repository.UserRepository;
import Tourmate.accompany.service.MyTourService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/myTour")
public class MyTourController {
    @Autowired
    private MyTourService myTourService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MyTourRepository myTourRepository;

    //전체 지역 불러오기
    @GetMapping("/allArea")
    public String getAllArea() {
        return myTourService.getAllArea();
    }

    //특정 지역 불러오기
    @GetMapping("/areaByCode/{areaCode}")
    public String getAreaByCode(@PathVariable Long areaCode) {
        return myTourService.getAreaByCode(areaCode);
    }

    //지역별 관광정보 불러오기
    //주소 예시: http://localhost:8080/api/myTour/tourInfo/1?sigunguCode=10

    @GetMapping("/tourInfo/{areaCode}")
    public String TourInfo(@PathVariable Long areaCode,
                           @RequestParam(required = false) Long sigunguCode) {
        return myTourService.getTourInfoByArea(areaCode, sigunguCode);
    }

    //관광지 공통정보 조회
    @GetMapping("/commonInfo/{contentId}")
    public String getCommonInfo(@PathVariable Long contentId){
        return myTourService.getDetailInfo1(contentId);
    }

    //관광지 소개정보 조회
    @GetMapping("/introInfo/{contentId}/{contentTypeId}")
    public String getIntroInfo(@PathVariable Long contentId, @PathVariable Long contentTypeId){
        return myTourService.getDetailInfo2(contentId, contentTypeId);
    }


    // 전체 내 여행 목록 조회
    @GetMapping("/list")
    public ResponseEntity<List<MyTourDetailDto>> getMyTours(@RequestParam Long userId) {
        List<MyTourDetailDto> tours = myTourService.getTourDetailsByUserId(userId);
        return ResponseEntity.ok(tours);
    }


    //여행일정 생성
    @PostMapping("/create")
    public MyTourDetailResponse createMyTour(@RequestBody MyTourCreatedRequest request) {
        return myTourService.createTour(request); // 서비스에서 DTO 반환
    }

    //여행일정 상세
    @GetMapping("/{id}")
    public MyTourDetailResponse getMyTourDetail(@PathVariable Long id){
        System.out.println("상세 여행 요청 (쿼리): " + id);
        return myTourService.getTourDetail(id);
    }

    //여행일정 수정
    @PutMapping("/{id}")
    public MyTourDetailResponse updateMyTour(@PathVariable Long id, @RequestBody MyTourCreatedRequest request) {
        return myTourService.updateTour(id, request);
    }

    //여행일정 삭제
    @DeleteMapping("/{id}")
    public void deleteMyTour(@PathVariable Long id) {
        myTourService.deleteTour(id);
    }


    //동반자 추가
    @PostMapping("/{id}/companion")
    public void addCompanion(@PathVariable Long id, @RequestParam Long userId) {
        myTourService.addParticipants(id, userId);
    }

    //동반자 삭제
    @DeleteMapping("/{id}/companion")
    public void deleteCompanion(@PathVariable Long id, @RequestParam Long userId) {
        myTourService.deleteParticipants(id, userId);
    }

    // 즐겨찾기 토글 (추가/삭제)
    @PostMapping("/{tourId}/favorite")
    public ResponseEntity<Map<String, Boolean>> toggleFavorite(@PathVariable Long tourId,
                                                               @RequestParam Long userId) {
        boolean isFavorite = myTourService.toggleTourFavorite(userId, tourId);
        return ResponseEntity.ok(Collections.singletonMap("isFavorite", isFavorite));
    }

}
