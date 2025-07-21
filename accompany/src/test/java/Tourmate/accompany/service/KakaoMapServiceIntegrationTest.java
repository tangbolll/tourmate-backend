package Tourmate.accompany.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class KakaoMapServiceIntegrationTest {

    @Autowired
    private KakaoMapService kakaoMapService;

    @Test
    void getDistanceAndEstimatedTime_callsRealApi() {
        // Given: 서울역과 부산역의 실제 위도/경도
        double startLat = 37.5559; // 서울역 위도
        double startLon = 126.9723; // 서울역 경도
        double endLat = 35.1149917;  // 부산역 위도
        double endLon = 129.0420889; // 부산역 경도

        // When
        KakaoMapService.DistanceInfo distanceInfo = kakaoMapService.getDistanceAndEstimatedTime(
                startLat, startLon, endLat, endLon);

        // Then
        assertNotNull(distanceInfo); // 결과가 null이 아닌지 확인
        assertTrue(distanceInfo.getDistanceKm() > 0); // 거리가 0보다 큰지 확인
        assertTrue(distanceInfo.getEstimatedTravelTimeSec() > 0); // 예상 소요 시간이 0보다 큰지 확인

        // 실제 출력값 확인 (테스트 보고서에서 확인 가능)
        System.out.println("Integration Test - Actual Distance (km): " + distanceInfo.getDistanceKm());
        System.out.println("Integration Test - Actual Estimated Travel Time (sec): " + distanceInfo.getEstimatedTravelTimeSec());

        // 특정 값으로 단언하려면, 실제 API 응답을 기반으로 오차 범위를 고려하여 설정해야 합니다.
        // 예를 들어, 서울-부산 거리가 대략 320km라고 가정하고 오차 범위를 넉넉하게 설정:
        // assertEquals(320.0, distanceInfo.getDistanceKm(), 50.0); // 50km 오차 허용
    }
}