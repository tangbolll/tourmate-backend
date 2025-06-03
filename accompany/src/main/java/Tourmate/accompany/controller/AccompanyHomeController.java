package Tourmate.accompany.controller;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.dto.AccompanyDetailResponse;
import Tourmate.accompany.dto.AccompanyHomeResponse;
import Tourmate.accompany.service.AccompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accompany")
public class AccompanyHomeController {
    private final AccompanyService accompanyService;

    public AccompanyHomeController(AccompanyService accompanyService){
        this.accompanyService = accompanyService;
    }

    @GetMapping
    public List<Accompany> getAllAccompanies() {
        return accompanyService.getAllAccompanies();
    }

    @PostMapping
    public Accompany createAccompany(@RequestBody Accompany accompany) {
        return accompanyService.save(accompany);
    }
}
