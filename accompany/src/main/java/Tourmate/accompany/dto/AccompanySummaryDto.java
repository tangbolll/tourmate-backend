package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Accompany;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class AccompanySummaryDto {
    private Long id;
    private String title;
    private String location;
    private String mainImageUrl;
    private LocalDate tripStartDate;
    private LocalDate tripEndDate;
    private long currentParticipants;
    private long maxRecruit;
    
    // 🔥 누락된 태그 필드들 추가
    private String gender;
    private Set<String> category;
    private Set<String> ageGroup;
    private List<String> tag;

    // 🔥 생성자를 12개 파라미터로 업데이트
    public AccompanySummaryDto(Long id, String title, String location, String mainImageUrl, 
                              LocalDate tripStartDate, LocalDate tripEndDate, 
                              long currentParticipants, long maxRecruit,
                              String gender, Set<String> category, Set<String> ageGroup, List<String> tag) {
        this.id = id;
        this.title = title;
        this.location = location;
        this.mainImageUrl = mainImageUrl;
        this.tripStartDate = tripStartDate;
        this.tripEndDate = tripEndDate;
        this.currentParticipants = currentParticipants;
        this.maxRecruit = maxRecruit;
        this.gender = gender;
        this.category = category;
        this.ageGroup = ageGroup;
        this.tag = tag;
    }
}