package Tourmate.accompany.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.Map;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

public class KakaoMapServiceTest {

    @Mock
    private RestTemplate restTemplate;

    private KakaoMapService kakaoMapService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        kakaoMapService = new KakaoMapService(restTemplate);
    }

    @Test
    void getDistanceAndEstimatedTime_returnsDummyData() {
        // Given
        double startLat = 37.5559; // 서울역 위도
        double startLon = 126.9723; // 서울역 경도
        double endLat = 35.1149917;  // 부산역 위도
        double endLon = 129.0420889; // 부산역 경도

        // Mocking RestTemplate response
        // 실제 API 호출 로직이 구현되었으므로, 더미 데이터 대신 실제 API 응답과 유사한 Map을 반환하도록 Mocking
        Map<String, Object> mockResponse = Map.of(
                "routes", List.of(
                        Map.of(
                                "summary", Map.of(
                                        "distance", 320000, // 320 km
                                        "duration", 12600 // 3시간 30분 (초)
                                )
                        )
                )
        );
        when(restTemplate.exchange(anyString(), any(HttpMethod.class), any(HttpEntity.class), eq(Map.class)))
                .thenReturn(new ResponseEntity<>(mockResponse, HttpStatus.OK));

        // When
        KakaoMapService.DistanceInfo distanceInfo = kakaoMapService.getDistanceAndEstimatedTime(
                startLat, startLon, endLat, endLon);

        // Print actual results
        System.out.println("Actual Distance (km): " + distanceInfo.getDistanceKm());
        System.out.println("Actual Estimated Travel Time (sec): " + distanceInfo.getEstimatedTravelTimeSec());

        // Then
        assertEquals(320.0, distanceInfo.getDistanceKm(), 0.001); // 실제 API 응답 기반으로 확인
        assertEquals(12600, distanceInfo.getEstimatedTravelTimeSec()); // 실제 API 응답 기반으로 확인
    }
}