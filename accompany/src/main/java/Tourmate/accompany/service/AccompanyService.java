package Tourmate.accompany.service;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.repository.AccompanyRepository;

import java.util.Optional;

public class AccompanyService {
    private final AccompanyRepository accompanyRepository;
    public AccompanyService(AccompanyRepository accompanyRepository) {
        this.accompanyRepository = accompanyRepository;
    }

    // 동행 홈 화면
    // 1. 동행 상태
    // 2. 동행 피드
    // 3. 검색
    // 4. 필터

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

}
