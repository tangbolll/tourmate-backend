package Tourmate.accompany.service;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.TravelSchedule;
import Tourmate.accompany.dto.ScheduleCreateRequest;
import Tourmate.accompany.repository.MyTourRepository;
import Tourmate.accompany.repository.TravelScheduleRepository;
import Tourmate.accompany.repository.UserRepository;

import java.util.Optional;

public class TravleScheduleService {

    private final TravelScheduleRepository travelScheduleRepository;
    private final MyTourRepository myTourRepository;

    public TravleScheduleService(TravelScheduleRepository travelScheduleRepository, MyTourRepository myTourRepository) {
        this.myTourRepository = myTourRepository;
        this.travelScheduleRepository = travelScheduleRepository;
    }

    //스케줄 생성, 조회, 수정?, 삭제
    public TravelSchedule createSchedule(ScheduleCreateRequest newSchedule) {
        TravelSchedule travelSchedule = new TravelSchedule();

        MyTour travel = myTourRepository.findById(newSchedule.getTravelId())
                .orElseThrow(() -> new IllegalArgumentException("여행이 존재하지 않습니다."));

        travelSchedule.setId(newSchedule.getId());
        travelSchedule.setDate(newSchedule.getDate());
        travelSchedule.setTimeSlot(newSchedule.getTimeSlot());
        travelSchedule.setTitle(newSchedule.getTitle());
        travelSchedule.setTag(newSchedule.getTag());
        travelSchedule.setAttributeTitle(newSchedule.getAttributeTitle());
        travelSchedule.setLocation(newSchedule.getLocation());
        travelSchedule.setLatitude(newSchedule.getLatitude());
        travelSchedule.setLongitude(newSchedule.getLongitude());
        travelSchedule.setMemo(newSchedule.getMemo());

        return travelScheduleRepository.save(travelSchedule);
    }

    public Optional<TravelSchedule> getScheduleById(Long id){
        return travelScheduleRepository.findById(id);
    }

    public void deleteSchedule(Long id) {
        TravelSchedule target=travelScheduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("스케쥴이 존재하지 않습니다."));
        travelScheduleRepository.delete(target);
    }

}
