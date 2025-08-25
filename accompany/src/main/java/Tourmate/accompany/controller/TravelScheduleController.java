package Tourmate.accompany.controller;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.TravelSchedule;
import Tourmate.accompany.dto.MyTourCreatedRequest;
import Tourmate.accompany.dto.MyTourScheduleRequest;
import Tourmate.accompany.dto.ScheduleCreateRequest;
import Tourmate.accompany.dto.TravelScheduleDTO;
import Tourmate.accompany.service.MyTourService;
import Tourmate.accompany.service.TravelScheduleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/travelSchedule")
public class TravelScheduleController {

    @Autowired
    private TravelScheduleService travelScheduleService;

    //각 여행 별 여행스케줄 불러오기
    @GetMapping("/travel/{travelId}")
    public List<TravelScheduleDTO> getAllSchedulesByTravel(@PathVariable Long travelId) {
        return travelScheduleService.getAllSchedules(travelId);
    }

    //여행스케줄 생성
    @PostMapping("/create")
    public TravelSchedule createTravelSchedule(@RequestBody ScheduleCreateRequest request) {
        TravelSchedule newTravelSchedule = travelScheduleService.createSchedule(request);
        return newTravelSchedule;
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
    public TravelSchedule updateSchedule(@PathVariable Long id, @RequestBody ScheduleCreateRequest request){
        TravelSchedule updateSchedule = travelScheduleService.updateSchedule(id, request);
        return updateSchedule;
    }

    //날짜별 여행스케줄 조회
    @GetMapping("/scheduleByDate")
    public List<TravelSchedule> getSchedulesByDate(
            @RequestParam Long travelId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return travelScheduleService.getSchedulesByDate(travelId, date);
    }

}
