package Tourmate.accompany.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class RegionDTO {
    private Long areaCode;
    private String areaName;
    private List<SigunguDTO> sigungu;

    @Getter
    @Setter
    public static class SigunguDTO {
        private Long key;    // 시군구 코드
        private String name; // 시군구 이름
    }
}