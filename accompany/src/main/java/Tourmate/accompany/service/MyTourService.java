package Tourmate.accompany.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.URISyntaxException;

@Service
public class MyTourService {
    @Value("${tour.api.key}")
    private String serviceKey;

    // 시도 지역 코드 조회 1 : 광역자치단체 정보 반환
    public String getAllArea() {
        String url = "http://apis.data.go.kr/B551011/KorService2/areaCode2"
                + "?serviceKey=" + serviceKey
                + "&numOfRows=17"
                //+ "&pageNo=1"
                + "&MobileOS=ETC"
                + "&MobileApp=TourMate"
                + "&_type=json";
        URI uri = null;
        try {
            uri = new URI(url);
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
        RestTemplate restTemplate = new RestTemplate();
        String jsonString = restTemplate.getForObject(uri, String.class);
        return restTemplate.getForObject(uri, String.class);
    }

    // 시도 지역 코드 조회 2 : 광역자치단체 코드를 받아 기초자치단체 정보 반환
    public String getAreaByCode(Long areaCode) {
        String url = "http://apis.data.go.kr/B551011/KorService2/areaCode2"
                + "?serviceKey=" + serviceKey
                + "&numOfRows=100" //최대한 크게 만들어둠!
                //+ "&pageNo=1"
                + "&MobileOS=ETC"
                + "&MobileApp=TourMate"
                + "&_type=json"
                + "&areaCode=" + areaCode;
        URI uri = null;
        try {
            uri = new URI(url);
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
        RestTemplate restTemplate = new RestTemplate();
        String jsonString = restTemplate.getForObject(uri, String.class);
        return restTemplate.getForObject(uri, String.class);
    }

    // 지역 기반 관광 정보 조회(전부 다)
    public String getTourInfoByArea() {
        String url = "http://apis.data.go.kr/B551011/KorService2/areaBasedList2"
                + "?serviceKey=" + serviceKey
                + "&numOfRows=10"
                + "&pageNo=1"
                + "&MobileOS=ETC"
                + "&MobileApp=TourMate"
                + "&_type=json";
        URI uri = null;
        try {
            uri = new URI(url);
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
        RestTemplate restTemplate = new RestTemplate();
        String jsonString = restTemplate.getForObject(uri, String.class);
        return restTemplate.getForObject(uri, String.class);
    }
}
