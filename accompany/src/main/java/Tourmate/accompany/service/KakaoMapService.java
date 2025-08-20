package Tourmate.accompany.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.List;

@Service
public class KakaoMapService {

    private final RestTemplate restTemplate;
    @Value("${kakao.client.id}")
    private String kakaoRestApiKey;

    public KakaoMapService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public DistanceInfo getDistanceAndEstimatedTime(
            double startLatitude, double startLongitude,
            double endLatitude, double endLongitude) {

        String apiUrl = "https://apis-navi.kakaomobility.com/v1/directions";

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(apiUrl)
                .queryParam("origin", startLongitude + "," + startLatitude)
                .queryParam("destination", endLongitude + "," + endLatitude);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "KakaoAK " + kakaoRestApiKey);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                builder.toUriString(),
                HttpMethod.GET,
                entity,
                Map.class
        );

        Map<String, Object> responseBody = response.getBody();

        double distanceKm = 0.0;
        long estimatedTravelTimeSec = 0L;

        if (responseBody != null && responseBody.containsKey("routes")) {
            List<Map<String, Object>> routes = (List<Map<String, Object>>) responseBody.get("routes");
            if (!routes.isEmpty()) {
                Map<String, Object> route = routes.get(0); // 첫 번째 경로 사용
                if (route.containsKey("summary")) {
                    Map<String, Object> summary = (Map<String, Object>) route.get("summary");
                    if (summary.containsKey("distance")) {
                        distanceKm = ((Integer) summary.get("distance")).doubleValue() / 1000.0; // 미터를 킬로미터로 변환
                    }
                    if (summary.containsKey("duration")) {
                        estimatedTravelTimeSec = ((Integer) summary.get("duration")).longValue(); // 초 단위
                    }
                }
            }
        }

        return new DistanceInfo(distanceKm, estimatedTravelTimeSec);
    }

    // 거리 및 시간 정보를 담을 내부 클래스 (자동차 길찾기)
    public static class DistanceInfo {
        private double distanceKm;
        private long estimatedTravelTimeSec;

        public DistanceInfo(double distanceKm, long estimatedTravelTimeSec) {
            this.distanceKm = distanceKm;
            this.estimatedTravelTimeSec = estimatedTravelTimeSec;
        }

        public double getDistanceKm() {
            return distanceKm;
        }

        public long getEstimatedTravelTimeSec() {
            return estimatedTravelTimeSec;
        }
    }
}