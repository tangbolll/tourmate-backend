package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccompanyMinimalDto {
    private Long id;
    private String title;
    private String location;
    private String mainImageUrl;

    public AccompanyMinimalDto(Long id, String title, String location, String mainImageUrl) {
        this.id = id;
        this.title = title;
        this.location = location;
        this.mainImageUrl = mainImageUrl;
    }
}
