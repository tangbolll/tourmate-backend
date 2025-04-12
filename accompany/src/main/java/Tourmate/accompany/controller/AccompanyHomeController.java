package Tourmate.accompany.controller;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.service.AccompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class AccompanyHomeController {
    private final AccompanyService accompanyService;

    @Autowired
    public AccompanyHomeController(AccompanyService accompanyService){
        this.accompanyService = accompanyService;
    }

    //동행 홈
    @GetMapping("/accompany/home")
    public String list(Model model){
        Accompany accompany = new Accompany();
        accompany.getApplyMember();
        accompany.getMember();
    }
}
