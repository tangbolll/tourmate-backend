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
    @ElementCollection
    private List<Long> areaCode = new ArrayList<>(); //시도 코드
    @ElementCollection
    private List<Long> sigunguCode = new ArrayList<>(); //시군구 코드
    @ElementCollection
    private List<String> areaName;
    @ElementCollection
    private List<String> sigunguName;

    private Long periodType;

    //periodType = 날짜별
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate startDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate endDate;

    //periodType = 일정별
    private Integer nightCount;  //n박
    private Integer dayCount;  //n일

    @JsonIgnore
    @OneToMany(mappedBy = "travel", cascade = CascadeType.ALL)
    private List<TravelSchedule> schedules = new ArrayList<>();


    //owner
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    @JsonIgnore
    private User owner;

    //participant
    @ManyToMany(mappedBy = "myTourParticipant")
    private List<User> participants = new ArrayList<>();

    @Column(nullable = false)
    private Boolean isFavorite = false;
}
