package Tourmate.accompany.service;

import Tourmate.accompany.controller.AccompanyHomeController;
import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.repository.AccompanyRepository;
import Tourmate.accompany.repository.MemoryAccompanyRepository;

import javax.swing.text.html.Option;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class AccompanyService {
    private final AccompanyRepository accompanyRepository;
    public AccompanyService(AccompanyRepository accompanyRepository) {
        this.accompanyRepository = accompanyRepository;
    }

    // 동행 홈 화면
    // 동행 상태 : 내가 신청 했던 이력 있는 모든 동행
    public Optional<Accompany> state(Long userId){
        return accompanyRepository.findByUserId(userId);
    }state


    // 동행 피드 : 모든 동행 표시
    public List<Accompany> showFeed(){
        return accompanyRepository.findAll();
    }


    // 검색 : 동일한것만 리턴
    public Accompany searchAccompany(String title){
        return accompanyRepository.searchByTitle(title)
                .orElseThrow(() -> new IllegalArgumentException("동행이 존재하지 않습니다."));

    }

    //동행 필터
    public List<Accompany> filteredAccompany(String location, LocalDate startDate, LocalDate endDate, String gender, List<String> ageRange, List<String> category){
        return accompanyRepository.filterSearch(location,startDate,endDate,gender,ageRange,category);
    }


    // 동행 상세 화면
    public Optional<Accompany> getAccompanyById(Long id) {
        return accompanyRepository.findById(id);
    }

    // 동행 생성
    public Accompany createAccompany(Accompany accompany) {
        return accompanyRepository.save(accompany);
    }

    // 동행 수정
    public Accompany updateAccompany(Long id, Accompany updated) {
        Accompany existing = accompanyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("동행이 존재하지 않습니다."));

        // 필요한 필드만 업데이트
        existing.setTitle(updated.getTitle());
        existing.setLocation(updated.getLocation());
        existing.setTravelStartDate(updated.getTravelStartDate());
        existing.setTravelEndDate(updated.getTravelEndDate());
        existing.setGender(updated.getGender());
        existing.setAgeRange(updated.getAgeRange());
        existing.setCategory(updated.getCategory());

        return existing;
    }

    // 동행 삭제
    public void deleteAccompny(Long id){
        Accompany target = accompanyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("동행이 존재하지 않습니다."));

        accompanyRepository.delete(target);

    }
    }
