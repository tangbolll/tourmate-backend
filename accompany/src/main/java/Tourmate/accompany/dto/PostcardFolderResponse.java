package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Postcard;
import Tourmate.accompany.domain.PostcardFolder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class PostcardFolderResponse {
    private Long id;
    private String title;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<PostcardResponse> postcards;

    public PostcardFolderResponse(PostcardFolder folder) {
        this.id = folder.getId();
        this.title = folder.getTitle();
        this.startDate = folder.getStartDate();
        this.endDate = folder.getEndDate();
        this.postcards = folder.getPostcards().stream()
            .map(PostcardResponse::new)
            .collect(Collectors.toList());
    }

}

