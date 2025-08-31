package Tourmate.accompany.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class Region {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long areaCode;
    private String areaName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tour_id")
    @JsonIgnore
    private MyTour tour;

    @OneToMany(mappedBy = "region", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Sigungu> sigunguList = new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        // 1. MyTour가 아닌 Region 타입으로 변환해야 합니다.
        Region region = (Region) o;

        // 2. 현재 객체(this)의 id와 비교 대상 객체(region)의 id를 비교해야 합니다.
        return this.id != null && this.id.equals(region.getId());
    }

    @Override
    public int hashCode() {
        // 3. ID를 기준으로 hashCode를 생성하는 것이 더 정확합니다.
        return java.util.Objects.hash(this.id);
    }

}