package Tourmate.accompany.dto;

import java.util.List;

public class BatchLikeStatusRequest {
    private List<Long> accompanyIds;
    private Long userId;

    // Getters and Setters
    public List<Long> getAccompanyIds() {
        return accompanyIds;
    }

    public void setAccompanyIds(List<Long> accompanyIds) {
        this.accompanyIds = accompanyIds;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
