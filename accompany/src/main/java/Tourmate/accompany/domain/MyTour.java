package Tourmate.accompany.domain;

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
    private List<Long> areaCode; //시도 코드
    private List<Long> sigunguCode; //시군구 코드

    private Long periodType;

    //periodType = 날짜별
    private LocalDate startDate;
    private LocalDate endDate;

    //periodType = 일정별
    private Integer nightCount;  //n박
    private Integer dayCount;  //n일

    private boolean isFavorite;

    @OneToMany(mappedBy = "travel", cascade = CascadeType.ALL)
    private List<TravelSchedule> schedules;

    //owner
    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;

    //participant
    @ManyToMany(mappedBy = "myTourParticipant")
    private List<User> participants = new ArrayList<>();


}
