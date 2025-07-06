package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
public class AccompanyCreateRequest {

    private Long userId;
    private String title;
    private String location;
    private String meetPlace;

    private LocalDate travelStartDate;
    private LocalDate travelEndDate;

    private LocalDate recStartDate;
    private LocalDate recEndDate;

    private String intro;
    
    private List<MultipartFile> images;
    
    private String gender;
    private List<String> ageGroup;
    private List<String> category;
    private List<String> tag;
    private long maxRecruit;
    private LocalDateTime createdAt;

    // Lombok이 자동으로 getter/setter를 만들어주므로 수동 추가 불필요
}