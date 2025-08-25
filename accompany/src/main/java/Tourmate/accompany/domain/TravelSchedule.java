package Tourmate.accompany.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Getter
@Setter
public class TravelSchedule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate date;

    private String timeSlot; //HH:mm ~ HH:mm

    private String title;
    private String tag;

    //관광지 정보 (API)
    private String attributeTitle;
    private String location;
    private double latitude;
    private double longitude;

    @Column(length = 1000)
    private String memo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "travel_id")
    private MyTour travel;
    private String tip;

    private int stayDuration;

}

