package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class AccompanyImageDto {
    private Long id;
    private Set<String> imageUrls;

    public AccompanyImageDto(Long id, java.util.Collection<String> imageUrls) {
        this.id = id;
        this.imageUrls = new java.util.HashSet<>(imageUrls);
    }
}
