package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List; // Import List

@Getter
@Setter
public class MyTourBriefResponse {
    private Long id;
    private String title;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<UserResponse> members; // Added


    public MyTourBriefResponse(Long id, String title, LocalDate startDate, LocalDate endDate, List<UserResponse> members) { // Modified constructor
        this.id = id;
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
        this.members = members; // Added
    }
}
