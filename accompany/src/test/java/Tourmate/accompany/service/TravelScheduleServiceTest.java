package Tourmate.accompany.service;

import Tourmate.accompany.domain.DistanceCache;
import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.TravelSchedule;
import Tourmate.accompany.dto.ScheduleCreateRequest;
import Tourmate.accompany.repository.DistanceCacheRepository;
import Tourmate.accompany.repository.MyTourRepository;
import Tourmate.accompany.repository.TravelScheduleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TravelScheduleServiceTest {

    @Mock
    private TravelScheduleRepository travelScheduleRepository;
    @Mock
    private MyTourRepository myTourRepository;
    @Mock
    private DistanceCacheRepository distanceCacheRepository;
    @Mock
    private KakaoMapService kakaoMapService;

    @InjectMocks
    private TravelScheduleService travelScheduleService;

    private MyTour myTour;
    private TravelSchedule existingSchedule1;
    private TravelSchedule existingSchedule2;

    @BeforeEach
    void setUp() {
        myTour = new MyTour();
        myTour.setId(1L);

        existingSchedule1 = new TravelSchedule();
        existingSchedule1.setId(10L);
        existingSchedule1.setTravel(myTour);
        existingSchedule1.setDate(LocalDate.of(2025, 7, 16));
        existingSchedule1.setLatitude(37.5665);
        existingSchedule1.setLongitude(126.9780);

        existingSchedule2 = new TravelSchedule();
        existingSchedule2.setId(11L);
        existingSchedule2.setTravel(myTour);
        existingSchedule2.setDate(LocalDate.of(2025, 7, 16));
        existingSchedule2.setLatitude(37.5700);
        existingSchedule2.setLongitude(126.9800);
    }

    @Test
    void createSchedule_calculatesAndCachesDistances() {
        // Given
        ScheduleCreateRequest request = new ScheduleCreateRequest();
        request.setTravelId(1L);
        request.setDate(LocalDate.of(2025, 7, 16));
        request.setLatitude(37.5600);
        request.setLongitude(126.9700);

        TravelSchedule newSchedule = new TravelSchedule();
        newSchedule.setId(12L);
        newSchedule.setTravel(myTour);
        newSchedule.setDate(LocalDate.of(2025, 7, 16));
        newSchedule.setLatitude(37.5600);
        newSchedule.setLongitude(126.9700);

        when(myTourRepository.findById(1L)).thenReturn(Optional.of(myTour));
        when(travelScheduleRepository.save(any(TravelSchedule.class))).thenReturn(newSchedule);
        when(travelScheduleRepository.findByTravelIdAndDate(1L, LocalDate.of(2025, 7, 16)))
                .thenReturn(Arrays.asList(existingSchedule1, existingSchedule2, newSchedule));

        when(kakaoMapService.getDistanceAndEstimatedTime(anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(new KakaoMapService.DistanceInfo(10.0, 600L)); // 더미 거리 정보

        // When
        travelScheduleService.createScheduleAndReturnTour(request);

        // Then
        // save가 1번 호출되는지 (새로운 스케줄 저장)
        verify(travelScheduleRepository, times(1)).save(any(TravelSchedule.class));
        // distanceCacheRepository.save가 4번 호출되는지 (새로운 스케줄과 기존 2개 스케줄 간의 양방향 거리)
        verify(distanceCacheRepository, times(4)).save(any(DistanceCache.class));
        // kakaoMapService.getDistanceAndEstimatedTime가 4번 호출되는지
        verify(kakaoMapService, times(4)).getDistanceAndEstimatedTime(anyDouble(), anyDouble(), anyDouble(), anyDouble());
    }

    @Test
    void updateSchedule_calculatesAndCachesDistances() {
        // Given
        ScheduleCreateRequest request = new ScheduleCreateRequest();
        request.setTravelId(1L);
        request.setDate(LocalDate.of(2025, 7, 16));
        request.setLatitude(37.5600);
        request.setLongitude(126.9700);

        TravelSchedule updatedSchedule = new TravelSchedule();
        updatedSchedule.setId(10L); // 기존 스케줄 업데이트
        updatedSchedule.setTravel(myTour);
        updatedSchedule.setDate(LocalDate.of(2025, 7, 16));
        updatedSchedule.setLatitude(37.5600);
        updatedSchedule.setLongitude(126.9700);

        when(travelScheduleRepository.findById(10L)).thenReturn(Optional.of(existingSchedule1));
        when(travelScheduleRepository.save(any(TravelSchedule.class))).thenReturn(updatedSchedule);
        when(travelScheduleRepository.findByTravelIdAndDate(1L, LocalDate.of(2025, 7, 16)))
                .thenReturn(Arrays.asList(updatedSchedule, existingSchedule2));

        when(kakaoMapService.getDistanceAndEstimatedTime(anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(new KakaoMapService.DistanceInfo(10.0, 600L)); // 더미 거리 정보

        // When
        travelScheduleService.updateSchedule(10L, request);

        // Then
        // save가 1번 호출되는지 (스케줄 업데이트)
        verify(travelScheduleRepository, times(1)).save(any(TravelSchedule.class));
        // distanceCacheRepository.save가 2번 호출되는지 (업데이트된 스케줄과 기존 1개 스케줄 간의 양방향 거리)
        verify(distanceCacheRepository, times(2)).save(any(DistanceCache.class));
        // kakaoMapService.getDistanceAndEstimatedTime가 2번 호출되는지
        verify(kakaoMapService, times(2)).getDistanceAndEstimatedTime(anyDouble(), anyDouble(), anyDouble(), anyDouble());
    }
}