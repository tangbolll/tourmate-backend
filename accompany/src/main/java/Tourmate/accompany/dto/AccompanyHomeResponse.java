package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Accompany;
import lombok.Getter;

import java.util.List;

@Getter
public class AccompanyHomeResponse {
    private List<Accompany> myAccompany; //상태
    private List<Accompany> feed; //피드

    public AccompanyHomeResponse(List<Accompany> myAccompany, List<Accompany> feed){
        this.myAccompany = myAccompany;
        this.feed = feed;
    }
}
