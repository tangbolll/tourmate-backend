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

    @Transactional
    public TravelScheduleDTO updateSchedule(Long id, ScheduleCreateRequest request) {
        // 1) 엔티티 조회
        TravelSchedule schedule = travelScheduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("스케줄이 존재하지 않습니다. ID: " + id));

        // 2) 필드 갱신
        applyUpdates(schedule, request);

        // 3) 저장
        TravelSchedule updated = travelScheduleRepository.save(schedule);

        // 4) DTO 변환 후 반환
        return new TravelScheduleDTO(updated);
    }

    /**
     * 🔹 엔티티 필드 업데이트 로직
     */
    private void applyUpdates(TravelSchedule s, ScheduleCreateRequest dto) {
        s.setDate(dto.getDate());
        s.setTimeSlot(dto.getTimeSlot());
        s.setTitle(dto.getTitle());
        s.setTag(dto.getTag());
        s.setAttributeTitle(dto.getAttributeTitle());
        s.setLocation(dto.getLocation());
        s.setLatitude(dto.getLatitude());
        s.setLongitude(dto.getLongitude());
        s.setMemo(dto.getMemo());
    }


    /**
     * 🔹 TravelSchedule 엔티티 필드 업데이트 메서드
     */
    private void updateEntityFields(TravelSchedule travelSchedule, ScheduleCreateRequest dto) {
        travelSchedule.setDate(dto.getDate());
        travelSchedule.setTimeSlot(dto.getTimeSlot());
        travelSchedule.setTitle(dto.getTitle());
        travelSchedule.setTag(dto.getTag());
        travelSchedule.setAttributeTitle(dto.getAttributeTitle());
        travelSchedule.setLocation(dto.getLocation());
        travelSchedule.setLatitude(dto.getLatitude());
        travelSchedule.setLongitude(dto.getLongitude());
        travelSchedule.setMemo(dto.getMemo());
    }

    /**
     * 🔹 거리 계산 및 캐싱 로직 (양방향 포함)
     */
    private void cacheDistances(TravelSchedule updatedSchedule, List<TravelSchedule> allSchedules) {
        for (TravelSchedule existingSchedule : allSchedules) {
            if (existingSchedule.getId().equals(updatedSchedule.getId())) {
                continue; // 자기 자신은 건너뜀
            }

            // updated -> existing
            cacheDistance(updatedSchedule, existingSchedule);

            // existing -> updated (양방향)
            cacheDistance(existingSchedule, updatedSchedule);
        }
    }

    /**
     * 🔹 개별 거리 계산 + 캐싱
     */
    private void cacheDistance(TravelSchedule from, TravelSchedule to) {
        KakaoMapService.DistanceInfo distanceInfo = kakaoMapService.getDistanceAndEstimatedTime(
                from.getLatitude(), from.getLongitude(),
                to.getLatitude(), to.getLongitude()
        );
        saveDistanceCache(from, to, distanceInfo);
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
