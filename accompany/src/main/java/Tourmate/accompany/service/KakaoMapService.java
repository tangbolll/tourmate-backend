package Tourmate.accompany.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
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

    // 거리 및 예상 시간 조회 (자동차 길찾기)
    public DistanceInfo getDistanceAndEstimatedTime(
            double startLatitude,
            double startLongitude,
            double endLatitude,
            double endLongitude
    ) {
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
                        distanceKm = ((Integer) summary.get("distance")).doubleValue() / 1000.0; // 미터 → km
                    }
                    if (summary.containsKey("duration")) {
                        estimatedTravelTimeSec = ((Integer) summary.get("duration")).longValue(); // 초 단위
                    }
                }
            }
        }

        return new DistanceInfo(distanceKm, estimatedTravelTimeSec);
    }

    // 거리 및 시간 정보를 담을 내부 클래스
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

    // 키워드로 장소 검색
    public List<Map<String, Object>> searchPlace(
            String keyword,
            Double x,
            Double y,
            Integer radius,
            String sort,
            Integer page,
            Integer size
    ) {
        try {
            StringBuilder url = new StringBuilder(
                    "https://dapi.kakao.com/v2/local/search/keyword.json?query="
            ).append(keyword);

            if (x != null && y != null) url.append("&x=").append(x).append("&y=").append(y);
            if (radius != null) url.append("&radius=").append(radius);
            if (sort != null) url.append("&sort=").append(sort);
            if (page != null) url.append("&page=").append(page);
            if (size != null) url.append("&size=").append(size);

            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "KakaoAK " + kakaoRestApiKey);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    url.toString(),
                    HttpMethod.GET,
                    entity,
                    Map.class
            );

            Map<String, Object> body = response.getBody();
            if (body == null || !body.containsKey("documents")) {
                return List.of(); // 빈 리스트 반환
            }

            Object documents = body.get("documents");
            if (documents instanceof List) {
                return (List<Map<String, Object>>) documents;
            } else {
                return List.of();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return List.of(); // 실패 시 빈 리스트 반환
        }
    }
}
