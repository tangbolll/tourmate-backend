package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Accompany;
import lombok.Getter;

import java.util.List;
import java.util.stream.Collectors;

@Getter
public class AccompanyHomeResponse {
    private List<AccompanyApplicationStatusDto> myAccompany; // Accompany → AccompanyDetailResponse
    private List<AccompanyFeedDto> feed;        // Accompany → AccompanyDetailResponse

    public AccompanyHomeResponse(List<AccompanyApplicationStatusDto> myAccompany, List<AccompanyFeedDto> feed) {
        this.myAccompany = myAccompany;
        this.feed = feed;
    }
}