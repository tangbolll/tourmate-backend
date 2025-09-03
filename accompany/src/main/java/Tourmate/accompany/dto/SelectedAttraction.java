package Tourmate.accompany.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SelectedAttraction {
    private String id;

    @JsonProperty("name")
    private String attractionName;
    private double latitude;
    private double longitude;
    private String location; // 주소
}