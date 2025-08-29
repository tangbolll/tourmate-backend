package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Accompany;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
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

    public AccompanySummaryDto(Long id, String title, String location, String mainImageUrl, LocalDate tripStartDate, LocalDate tripEndDate, long currentParticipants, long maxRecruit) {
        this.id = id;
        this.title = title;
        this.location = location;
        this.mainImageUrl = mainImageUrl;
        this.tripStartDate = tripStartDate;
        this.tripEndDate = tripEndDate;
        this.currentParticipants = currentParticipants;
        this.maxRecruit = maxRecruit;
    }
}