package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Postcard;
import Tourmate.accompany.domain.PostcardFolder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PostcardFolderResponse {
    private Long id;
    private String title;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<Postcard> postcards;

    public PostcardFolderResponse(PostcardFolder folder) {
        this.id = folder.getId();
        this.title = folder.getTitle();
        this.startDate = folder.getStartDate();
        this.endDate = folder.getEndDate();
        this.postcards = folder.getPostcards();
    }

}

