package Tourmate.accompany.service;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.TravelSchedule;
import Tourmate.accompany.dto.ScheduleCreateRequest;
import Tourmate.accompany.dto.ScheduleDetailResponse;
import Tourmate.accompany.dto.TravelScheduleDTO;
import Tourmate.accompany.repository.MyTourRepository;
import Tourmate.accompany.repository.DistanceCacheRepository;
import Tourmate.accompany.repository.TravelScheduleRepository;
import Tourmate.accompany.domain.DistanceCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class TravelScheduleService {

    private final TravelScheduleRepository travelScheduleRepository;
    private final MyTourRepository myTourRepository;
    private final DistanceCacheRepository distanceCacheRepository;
    private final KakaoMapService kakaoMapService;

    public TravelScheduleService(TravelScheduleRepository travelScheduleRepository,
                                 MyTourRepository myTourRepository,
                                 DistanceCacheRepository distanceCacheRepository,
                                 KakaoMapService kakaoMapService) {
        this.myTourRepository = myTourRepository;
        this.travelScheduleRepository = travelScheduleRepository;
        this.distanceCacheRepository = distanceCacheRepository;
        this.kakaoMapService = kakaoMapService;
    }

    //스케줄 생성, 조회, 수정, 삭제
    public TravelSchedule createSchedule(ScheduleCreateRequest newSchedule) {
        TravelSchedule travelSchedule = new TravelSchedule();

        MyTour travel = myTourRepository.findById(newSchedule.getTravelId())
                .orElseThrow(() -> new IllegalArgumentException("여행이 존재하지 않습니다."));

        travelSchedule.setDate(newSchedule.getDate());
        travelSchedule.setTimeSlot(newSchedule.getTimeSlot());
        travelSchedule.setTitle(newSchedule.getTitle());
        travelSchedule.setTag(newSchedule.getTag());
        travelSchedule.setAttributeTitle(newSchedule.getAttributeTitle());
        travelSchedule.setLocation(newSchedule.getLocation());
        travelSchedule.setLatitude(newSchedule.getLatitude());
        travelSchedule.setLongitude(newSchedule.getLongitude());
        travelSchedule.setMemo(newSchedule.getMemo());
        travelSchedule.setTravel(travel);

        TravelSchedule savedSchedule = travelScheduleRepository.save(travelSchedule);

        // 같은 여행에 속한 모든 스케줄 조회
        List<TravelSchedule> allSchedulesInMyTour = travelScheduleRepository.findByTravelIdAndDate(
                savedSchedule.getTravel().getId(), savedSchedule.getDate());

        // 새로 생성된 스케줄과 기존 스케줄들 간의 거리 계산 및 캐싱
        for (TravelSchedule existingSchedule : allSchedulesInMyTour) {
            if (!existingSchedule.getId().equals(savedSchedule.getId())) { // 자기 자신과의 거리는 계산하지 않음
                // savedSchedule -> existingSchedule
                KakaoMapService.DistanceInfo distanceInfo1 = kakaoMapService.getDistanceAndEstimatedTime(
                        savedSchedule.getLatitude(), savedSchedule.getLongitude(),
                        existingSchedule.getLatitude(), existingSchedule.getLongitude());
                saveDistanceCache(savedSchedule, existingSchedule, distanceInfo1);

                // existingSchedule -> savedSchedule (양방향 캐싱)
                KakaoMapService.DistanceInfo distanceInfo2 = kakaoMapService.getDistanceAndEstimatedTime(
                        existingSchedule.getLatitude(), existingSchedule.getLongitude(),
                        savedSchedule.getLatitude(), savedSchedule.getLongitude());
                saveDistanceCache(existingSchedule, savedSchedule, distanceInfo2);
            }
        }

        return savedSchedule;
    }

    private void saveDistanceCache(TravelSchedule startSchedule, TravelSchedule endSchedule, KakaoMapService.DistanceInfo distanceInfo) {
        DistanceCache distanceCache = new DistanceCache();
        distanceCache.setStartLatitude(startSchedule.getLatitude());
        distanceCache.setStartLongitude(startSchedule.getLongitude());
        distanceCache.setEndLatitude(endSchedule.getLatitude());
        distanceCache.setEndLongitude(endSchedule.getLongitude());
        distanceCache.setDistanceKm(distanceInfo.getDistanceKm());
        distanceCache.setEstimatedTravelTimeSec(distanceInfo.getEstimatedTravelTimeSec());
        distanceCacheRepository.save(distanceCache);
    }

    public Optional<TravelSchedule> getScheduleById(Long id){
        return travelScheduleRepository.findById(id);
    }

    public TravelSchedule updateSchedule(Long id, ScheduleCreateRequest updateSchedule){
        TravelSchedule travelSchedule = travelScheduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("스케줄이 존재하지 않습니다."));

        travelSchedule.setDate(updateSchedule.getDate());
        travelSchedule.setTimeSlot(updateSchedule.getTimeSlot());
        travelSchedule.setTitle(updateSchedule.getTitle());
        travelSchedule.setTag(updateSchedule.getTag());
        travelSchedule.setAttributeTitle(updateSchedule.getAttributeTitle());
        travelSchedule.setLocation(updateSchedule.getLocation());
        travelSchedule.setLatitude(updateSchedule.getLatitude());
        travelSchedule.setLongitude(updateSchedule.getLongitude());
        travelSchedule.setMemo(updateSchedule.getMemo());

        TravelSchedule updatedSchedule = travelScheduleRepository.save(travelSchedule);

        // 같은 여행에 속한 모든 스케줄 조회
        List<TravelSchedule> allSchedulesInMyTour = travelScheduleRepository.findByTravelIdAndDate(
                updatedSchedule.getTravel().getId(), updatedSchedule.getDate());

        // 업데이트된 스케줄과 기존 스케줄들 간의 거리 계산 및 캐싱
        for (TravelSchedule existingSchedule : allSchedulesInMyTour) {
            if (!existingSchedule.getId().equals(updatedSchedule.getId())) { // 자기 자신과의 거리는 계산하지 않음
                // updatedSchedule -> existingSchedule
                KakaoMapService.DistanceInfo distanceInfo1 = kakaoMapService.getDistanceAndEstimatedTime(
                        updatedSchedule.getLatitude(), updatedSchedule.getLongitude(),
                        existingSchedule.getLatitude(), existingSchedule.getLongitude());
                saveDistanceCache(updatedSchedule, existingSchedule, distanceInfo1);

                // existingSchedule -> updatedSchedule (양방향 캐싱)
                KakaoMapService.DistanceInfo distanceInfo2 = kakaoMapService.getDistanceAndEstimatedTime(
                        existingSchedule.getLatitude(), existingSchedule.getLongitude(),
                        updatedSchedule.getLatitude(), updatedSchedule.getLongitude());
                saveDistanceCache(existingSchedule, updatedSchedule, distanceInfo2);
            }
        }

        return updatedSchedule;
    }

    public void deleteSchedule(Long id) {
        TravelSchedule target=travelScheduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("스케쥴이 존재하지 않습니다."));
        travelScheduleRepository.delete(target);
    }

    //여행별 전체 스케줄 조회
    public List<TravelScheduleDTO> getAllSchedules(Long travelId) {
        List<TravelSchedule> schedules = travelScheduleRepository.findByTravelId(travelId);

        // 엔티티 리스트를 DTO 리스트로 변환하여 반환
        return schedules.stream()
                .map(TravelScheduleDTO::new)
                .collect(Collectors.toList());
    }

    //스케줄 날짜로 조회
    public List<TravelSchedule> getSchedulesByDate(Long travelId, LocalDate date) {
        return travelScheduleRepository.findByTravelIdAndDate(travelId, date);
    }

    public List<ScheduleDetailResponse> getSchedulesByTravelId(Long travelId) {
        return travelScheduleRepository.findByTravelId(travelId).stream()
                .map(ScheduleDetailResponse::new)
                .collect(Collectors.toList());
    }

}
