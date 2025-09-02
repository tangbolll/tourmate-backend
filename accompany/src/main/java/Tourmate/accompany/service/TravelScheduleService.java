package Tourmate.accompany.service;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.TravelSchedule;
import Tourmate.accompany.dto.MyTourDetailResponse;
import Tourmate.accompany.dto.ScheduleCreateRequest;
import Tourmate.accompany.dto.ScheduleDetailResponse;
import Tourmate.accompany.dto.TravelScheduleDTO;
import Tourmate.accompany.repository.MyTourRepository;
import Tourmate.accompany.repository.DistanceCacheRepository;
import Tourmate.accompany.repository.TravelScheduleRepository;
import Tourmate.accompany.domain.DistanceCache;
import org.springframework.http.ResponseEntity;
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
    @Transactional
    public MyTourDetailResponse createScheduleAndReturnTour(ScheduleCreateRequest request) {
        // 1. 여행 정보 조회
        MyTour travel = myTourRepository.findById(request.getTravelId())
                .orElseThrow(() -> new IllegalArgumentException("여행이 존재하지 않습니다."));

        TravelSchedule schedule = new TravelSchedule();
        schedule.setTravel(travel);

        // --- 👇 핵심 로직: 여행 타입에 따라 날짜 정보를 다른 필드에 저장 ---

        // 2. 여행 타입(1: 날짜 지정, 2: 기간 지정)을 확인합니다.
        if (travel.getPeriodType() == 1) {
            // 3-1. 날짜 지정 여행이면, 받은 문자열을 LocalDate로 변환하여 'date' 필드에 저장
            schedule.setDate(LocalDate.parse(request.getDate()));
            schedule.setRelativeDay(null); // 사용하지 않는 필드는 null 처리
        } else {
            // 3-2. 기간 지정 여행이면, 받은 "N일차" 문자열을 'relativeDay' 필드에 그대로 저장
            schedule.setRelativeDay(request.getDate());
            schedule.setDate(null); // 사용하지 않는 필드는 null 처리
        }

        // --- 👆 ---

        // 4. 나머지 정보 업데이트 (날짜 설정 로직이 없는 헬퍼 메소드 사용)
        applyUpdatesWithoutDate(schedule, request);

        // 5. DB에 저장
        travelScheduleRepository.save(schedule);

        travel.getSchedules().add(schedule);
        return new MyTourDetailResponse(travel);
    }

    private void applyUpdatesWithoutDate(TravelSchedule s, ScheduleCreateRequest dto) {
        // s.setDate(...);  <-- 날짜 관련 코드는 반드시 없어야 합니다.

        s.setTimeSlot(dto.getTimeSlot());
        s.setTitle(dto.getTitle());
        s.setTag(dto.getTag());
        s.setAttributeTitle(dto.getAttributeTitle());
        s.setLocation(dto.getLocation());
        s.setLatitude(dto.getLatitude());
        s.setLongitude(dto.getLongitude());
        s.setMemo(dto.getMemo());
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
        // 1. 엔티티 조회
        TravelSchedule schedule = travelScheduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("스케줄이 존재하지 않습니다. ID: " + id));
        MyTour travel = schedule.getTravel();

        // 2. --- 👇 핵심 날짜 처리 로직 (create 로직과 동일) ---
        String dateString = request.getDate();

        if (travel.getPeriodType() == 1) { // 날짜 지정 여행
            schedule.setDate(LocalDate.parse(dateString));
            schedule.setRelativeDay(null);
        } else { // 기간 지정 여행
            schedule.setRelativeDay(dateString);
            schedule.setDate(null);
        }
        // --- 👆 ---

        // 3. 날짜를 제외한 나머지 필드 업데이트
        schedule.update(request);

        // 4. @Transactional에 의해 자동 저장됨

        return new TravelScheduleDTO(schedule);
    }

    /**
     * 🔹 엔티티 필드 업데이트 로직
     */
    private void applyUpdates(TravelSchedule s, ScheduleCreateRequest dto, LocalDate scheduleDate) {
        // 👇 dto.getDate() 대신, 파라미터로 받은 scheduleDate를 사용합니다.
        s.setDate(scheduleDate);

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
    private void updateEntityFields(TravelSchedule travelSchedule, ScheduleCreateRequest dto, LocalDate scheduleDate) {
        travelSchedule.setDate(scheduleDate);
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
