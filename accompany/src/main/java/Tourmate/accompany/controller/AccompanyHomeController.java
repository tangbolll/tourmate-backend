package Tourmate.accompany.controller;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.dto.AccompanyDetailResponse;
import Tourmate.accompany.dto.AccompanyHomeResponse;
import Tourmate.accompany.service.AccompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/accompany")
public class AccompanyHomeController {
    private final AccompanyService accompanyService;

    public AccompanyHomeController(AccompanyService accompanyService){
        this.accompanyService = accompanyService;
    }
    //동행 홈
    @GetMapping("/home")
    public AccompanyHomeResponse getHomeData(@RequestParam Long userId) {
        List<Accompany> myAccompanies = accompanyService.state(userId);
        List<Accompany> feed = accompanyService.showFeed();
        return new AccompanyHomeResponse(myAccompanies, feed);
    }

    //동행 상세 페이지
    @GetMapping("/detail")
    public AccompanyDetailResponse getDetail(@RequestParam Long id){
        return accompanyService.getAccompanyById(id);
    }
}
