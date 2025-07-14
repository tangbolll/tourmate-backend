package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Accompany;
import lombok.Getter;

import java.util.List;
import java.util.stream.Collectors;

@Getter
public class AccompanyHomeResponse {
    private List<AccompanyDetailResponse> myAccompany; // Accompany → AccompanyDetailResponse
    private List<AccompanyDetailResponse> feed;        // Accompany → AccompanyDetailResponse

    public AccompanyHomeResponse(List<AccompanyDetailResponse> myAccompany, List<AccompanyDetailResponse> feed) {
        this.myAccompany = myAccompany;
        this.feed = feed;
    }
}