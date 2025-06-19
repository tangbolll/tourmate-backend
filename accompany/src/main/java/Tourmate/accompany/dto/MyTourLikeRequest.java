package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class MyTourLikeRequest {
    private List<Long> likeMyToursId;
}
