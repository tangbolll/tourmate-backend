package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Accompany;
import lombok.Getter;

import java.util.List;
import java.util.stream.Collectors;

@Getter
public class AccompanyHomeResponse {
    private List<AccompanyDetailResponse> myAccompany; // Accompany → AccompanyDetailResponse
    private List<AccompanyDetailResponse> feed;        // Accompany → AccompanyDetailResponse

    public AccompanyHomeResponse(List<Accompany> myAccompany, List<Accompany> feed) {
        // 엔티티를 Response DTO로 변환
        this.myAccompany = myAccompany.stream()
            .map(AccompanyDetailResponse::new)
            .collect(Collectors.toList());
            
        this.feed = feed.stream()
            .map(AccompanyDetailResponse::new)
            .collect(Collectors.toList());
    }
}