package Tourmate.accompany.dto;

import java.util.Map;

public class BatchLikeStatusResponse {
    private Map<Long, Boolean> likedStatuses;

    public BatchLikeStatusResponse(Map<Long, Boolean> likedStatuses) {
        this.likedStatuses = likedStatuses;
    }

    // Getter
    public Map<Long, Boolean> getLikedStatuses() {
        return likedStatuses;
    }

    public void setLikedStatuses(Map<Long, Boolean> likedStatuses) {
        this.likedStatuses = likedStatuses;
    }
}
