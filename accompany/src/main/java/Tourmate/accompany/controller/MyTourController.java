package Tourmate.accompany.controller;

import Tourmate.accompany.service.MyTourService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    @GetMapping("/allArea/{areaCode}")
    public String getAreaByCode(@PathVariable Long areaCode) {
        return myTourService.getAreaByCode(areaCode);
    }


    @GetMapping("/test/area-tourInfo")
    public String testTourInfo() {
        return myTourService.getTourInfoByArea();
    }
}

