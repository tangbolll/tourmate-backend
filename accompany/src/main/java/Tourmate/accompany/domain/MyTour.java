package Tourmate.accompany.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class MyTour {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private Long periodType;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    private Integer nightCount;
    private Integer dayCount;

    @JsonIgnore
    @OneToMany(mappedBy = "travel", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TravelSchedule> schedules = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    @JsonIgnore
    private User owner;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "mytour_participants",      // 중간에 생성될 조인 테이블 이름
            joinColumns = @JoinColumn(name = "mytour_id"),     // MyTour를 참조하는 외래키
            inverseJoinColumns = @JoinColumn(name = "user_id") // User를 참조하는 외래키
    )
    private List<User> participants = new ArrayList<>();

    @Column(nullable = false)
    private Boolean isFavorite = false;

    // ✅ 시도 + 시군구 계층
    @OneToMany(mappedBy = "tour", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Region> regions = new ArrayList<>();

    @Version
    @Column(nullable = false) // 데이터베이스에도 null이 들어가지 않도록 제약조건을 거는 것이 좋습니다.
    private Long version = 0L; // ✅ 이 부분이 핵심! 초기값을 0으로 설정합니다.
}
