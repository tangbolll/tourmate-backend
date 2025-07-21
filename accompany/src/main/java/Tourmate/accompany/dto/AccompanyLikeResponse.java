package Tourmate.accompany.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccompanyLikeResponse {
    private boolean isLiked;
    private int likeCount;
}
