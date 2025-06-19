package Tourmate.accompany.controller;

import Tourmate.accompany.service.MyTourService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MyTourController {
    @Autowired
    private MyTourService myTourService;

    @GetMapping("/test/area-code")
    public String testAreaCode() {
        return myTourService.getAreaCode();
    }
    @GetMapping("/test/area-tourInfo")
    public String testTourInfo() {
        return myTourService.getTourInfoByArea();
    }
}

