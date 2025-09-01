package Tourmate.accompany.dto;

import Tourmate.accompany.domain.MyTour;
import Tourmate.accompany.domain.Region;
import Tourmate.accompany.domain.Sigungu;
import lombok.Getter;
import lombok.Setter;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.util.*;

@Getter
@Setter
public class MyTourCreatedRequest {

    private String title;
    private List<RegionDTO> regions; // 계층형 구조

    private Long periodType; // 1= 날짜로, 2= 기간으로

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;
    private Integer nightCount;
    private Integer dayCount;

    private Long ownerId; // 로그인 유저에서 가져오는 걸로 변경

    public MyTourCreatedRequest() {
        this.regions = new ArrayList<>();
    }

    /**
     * MyTour에서 regions 계층 구조를 변환하는 메서드
     */
    public void setRegionsFromMyTour(MyTour myTour) {
        Map<Long, RegionDTO> regionMap = new HashMap<>();

        // 지역별 mapping
        for (Region r : myTour.getRegions()) {
            Long areaCode = r.getAreaCode();
            String areaName = r.getAreaName();

            RegionDTO region = regionMap.getOrDefault(areaCode, new RegionDTO());
            region.setAreaCode(areaCode);
            region.setAreaName(areaName);
            if (region.getSigungu() == null) {
                region.setSigungu(new ArrayList<>());
            }

            // 시군구 매핑
            for (Sigungu s : r.getSigunguList()) {
                RegionDTO.SigunguDTO sggDTO = new RegionDTO.SigunguDTO();
                sggDTO.setCode(s.getCode());
                sggDTO.setName(s.getName());

                // 중복 추가 방지
                if (!region.getSigungu().contains(sggDTO)) {
                    region.getSigungu().add(sggDTO);
                }
            }

            regionMap.put(areaCode, region);
        }

        this.regions = new ArrayList<>(regionMap.values());
    }

    @Getter
    @Setter
    public static class RegionDTO {
        private Long areaCode;
        private String areaName;
        private List<SigunguDTO> sigungu = new ArrayList<>();

        @Getter
        @Setter
        public static class SigunguDTO {
            private Long code;
            private String name;

            // equals/hashCode 추가 (중복 방지용)
            @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (o == null || getClass() != o.getClass()) return false;
                SigunguDTO that = (SigunguDTO) o;
                return Objects.equals(code, that.code);
            }

            @Override
            public int hashCode() {
                return Objects.hash(code);
            }
        }
    }
}

