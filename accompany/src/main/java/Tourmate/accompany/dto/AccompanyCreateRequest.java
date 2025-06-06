package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class AccompanyCreateRequest {

    private Long userId;
    private String title;
    private String location;
    private String meetingPoint;

    private LocalDate travelStartDate;
    private LocalDate travelEndDate;

    private LocalDate recruitmentStartDate;
    private LocalDate recruitmentEndDate;

    private String description;
    private List<String> imageUrl;
    private String gender;
    private List<String> ageRange;

    private List<String> category;
    private List<String> tag;
    private long maxParticipants;

    private LocalDateTime createdAt;
}
