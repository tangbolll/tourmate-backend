package Tourmate.accompany.dto;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PostcardFolderCreateRequest {
    private String title;
    private LocalDate startDate;
    private LocalDate endDate;
}
