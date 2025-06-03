package Tourmate.accompany.service;

import Tourmate.accompany.controller.AccompanyHomeController;
import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.repository.AccompanyRepository;
//import Tourmate.accompany.repository.MemoryAccompanyRepository;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class AccompanyService {
    private final AccompanyRepository accompanyRepository;
    public AccompanyService(AccompanyRepository accompanyRepository) {
        this.accompanyRepository = accompanyRepository;
    }

    public List<Accompany> getAllAccompanies() {
        return accompanyRepository.findAll();
    }

    public Accompany save(Accompany accompany){
        return accompanyRepository.save(accompany);
    }
}
