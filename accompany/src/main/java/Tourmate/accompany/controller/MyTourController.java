package Tourmate.accompany.controller;

import Tourmate.accompany.service.MyTourService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/myTour")
public class MyTourController {
    @Autowired
    private MyTourService myTourService;

    //전체 지역 불러오기
    @GetMapping("/allArea")
    public String getAllArea() {
        return myTourService.getAllArea();
    }

    //특정 지역 불러오기
    @GetMapping("/areaByCode/{areaCode}")
    public String getAreaByCode(@PathVariable Long areaCode) {
        return myTourService.getAreaByCode(areaCode);
    }

    //지역별 관광정보 불러오기
    //주소 예시: http://localhost:8080/api/myTour/tourInfo/1?sigunguCode=10

    @GetMapping("/tourInfo/{areaCode}")
    public String testTourInfo(@PathVariable Long areaCode,
                               @RequestParam(required = false) Long sigunguCode) {
        return myTourService.getTourInfoByArea(areaCode, sigunguCode);
    }
}

