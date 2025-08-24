package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SelectedAttraction {
    private String attractionName;
    private double latitude;
    private double longitude;
    private String location; // 주소
}