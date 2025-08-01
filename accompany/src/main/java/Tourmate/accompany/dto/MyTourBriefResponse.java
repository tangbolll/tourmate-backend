package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class MyTourBriefResponse {
    private Long id;
    private LocalDate startDate;
    private LocalDate endDate;

    public MyTourBriefResponse(Long id, LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.startDate = startDate;
        this.endDate = endDate;
    }
}
