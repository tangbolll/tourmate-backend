package Tourmate.accompany.controller;

import Tourmate.accompany.service.KakaoMapService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/map")
public class KakaoMapController {

    @Autowired
    private KakaoMapService kakaoMapService;

    // 키워드 검색 API
    // 예시: GET http://localhost:8080/map/search?keyword=스타벅스
    // GET http://localhost:8080/map/search?keyword=스타벅스&x=126.9780&y=37.5665&radius=1000&sort=distance&page=1&size=10
    @GetMapping("/search")
    public List<Map<String, Object>> searchPlace(
            @RequestParam String keyword,
            @RequestParam(required = false) Double x,
            @RequestParam(required = false) Double y,
            @RequestParam(required = false) Integer radius,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        return kakaoMapService.searchPlace(keyword, x, y, radius, sort, page, size);
    }
}
