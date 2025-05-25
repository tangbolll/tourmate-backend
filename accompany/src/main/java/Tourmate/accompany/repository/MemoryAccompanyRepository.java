package Tourmate.accompany.repository;

import Tourmate.accompany.domain.Accompany;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class MemoryAccompanyRepository implements AccompanyRepository {
    private static Map<Long, Accompany> store = new HashMap<>();
    private static long sequence = 0L;

    @Override
    public Accompany save(Accompany accompany){
        accompany.setId(++sequence);
        store.put(accompany.getId(), accompany);
        return accompany;
    }

    @Override
    public Optional<Accompany> findById(Long id){
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Accompany> findByUserId(Long userId){
        return store.values().stream()
                .filter(a -> (a.getMember() != null && a.getMember().contains(userId)) ||
                        (a.getApplyMember() != null && a.getApplyMember().contains(userId)))
                .collect(Collectors.toList());
    }

    @Override
    //유사도에 따른 검색 업데이트 필요함
    public List<Accompany> searchByTitle(String title){
        return store.values().stream()
                .filter(accompany -> accompany.getTitle().contains(title))
                .collect(Collectors.toList());
    }

    public static boolean hasIntersection(List<String> list1, List<String> list2) {
        return list1.stream().anyMatch(list2::contains);
    }

    @Override
    public List<Accompany> filterSearch(String location, LocalDate startDate, LocalDate endDate, String gender, List<String> ageRange, List<String> category){
        // 나중에 효율적으로 바꿔보자
        return store.values().stream()
                .filter(accompany -> location == null || location.isEmpty() || accompany.getLocation().equals(location)) //위치 필터링
                .filter(accompany -> startDate == null || !accompany.getTravelEndDate().isBefore(startDate)) // 여행 종료일이 시작일보다 뒤에 있어야 함
                .filter(accompany -> endDate == null || !accompany.getTravelStartDate().isAfter(endDate)) // 여행 시작일이 종료일보다 앞에 있어야 함
                .filter(accompany -> gender == null || gender.isEmpty() || accompany.getGender().equals(gender)) //성별 필터링
                .filter(accompany -> ageRange == null || ageRange.isEmpty() || hasIntersection(accompany.getAgeRange(), ageRange)) //나이 필터링(중복선택가능)
                .filter(accompany -> category == null || category.isEmpty() || hasIntersection(accompany.getCategory(), category)) //카테고리 필터링(중복선택가능)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(Accompany accompany) {
        store.remove(accompany.getId());
    }

    @Override
    public List<Accompany> findAll(){
        return new ArrayList<>(store.values());
    }

    public void clearStore(){
        store.clear();
    }


}
