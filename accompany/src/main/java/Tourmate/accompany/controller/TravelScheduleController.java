package Tourmate.accompany.controller;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.TravelSchedule;
import Tourmate.accompany.dto.*;
import Tourmate.accompany.service.MyTourService;
import Tourmate.accompany.service.TravelScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/travelSchedule")
public class TravelScheduleController {

    @Autowired
    private TravelScheduleService travelScheduleService;
    @Autowired
    private MyTourService myTourService;

    //각 여행 별 여행스케줄 불러오기
    @GetMapping("/travel/{travelId}")
    public List<TravelScheduleDTO> getAllSchedulesByTravel(@PathVariable Long travelId) {
        return travelScheduleService.getAllSchedules(travelId);
    }

    // 여행 스케줄 생성
    @PostMapping("/create")
    public ResponseEntity<TravelScheduleResponse> createTravelSchedule(@RequestBody ScheduleCreateRequest request) {
        TravelScheduleResponse newSchedule = travelScheduleService.createSchedule(request);
        return new ResponseEntity<>(newSchedule, HttpStatus.CREATED);
    }


    //여행스케줄 상세
    @GetMapping("/{id}")
    public Optional<TravelSchedule> getTravelScheduleDetail(@PathVariable Long id){
        System.out.println("상세 스케줄 요청 (쿼리): " + id);
        return travelScheduleService.getScheduleById(id);
    }

    //여행스케줄 삭제
    @DeleteMapping("/{id}")
    public void deleteTravelSchedule(@PathVariable Long id){
        travelScheduleService.deleteSchedule(id);
    }

    //여행스케줄 수정
    @PutMapping("/{id}")
    public ResponseEntity<MyTourDetailResponse> updateSchedule(@PathVariable Long id, @RequestBody ScheduleCreateRequest request) {
        MyTourDetailResponse response = myTourService.updateScheduleAndReturnTour(id, request);
        return ResponseEntity.ok(response);
    }

    //날짜별 여행스케줄 조회
    @GetMapping("/scheduleByDate")
    public List<TravelSchedule> getSchedulesByDate(
            @RequestParam Long travelId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return travelScheduleService.getSchedulesByDate(travelId, date);
    }

}