package Tourmate.accompany.repository;

import Tourmate.accompany.domain.Accompany;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AccompanyRepository {
    Accompany save(Accompany accompany);
    Optional<Accompany> findById(Long id);
    Optional<Accompany> findByUserId(Long id);
    Optional<Accompany> searchByTitle(String title);
    void delete(Accompany accompany);
    List<Accompany> filterSearch(String location, LocalDate startDate, LocalDate endDate, String gender, List<String> ageRange, List<String> category);
    List<Accompany> findAll();
}
