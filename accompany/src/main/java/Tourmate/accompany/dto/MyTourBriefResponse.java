package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class MyTourBriefResponse {
    private Long id;
    private String title;
    private LocalDate startDate;
    private LocalDate endDate;


    public MyTourBriefResponse(Long id, String title, LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
    }
}
