package Tourmate.accompany.domain;

import Tourmate.accompany.dto.ScheduleCreateRequest;
import com.fasterxml.jackson.annotation.JsonBackReference;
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

    @Column(nullable = true)
    private LocalDate date;

    // duration을 위한 필드
    @Column(nullable = true)
    private String dayDescription;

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

    @ManyToOne
    @JoinColumn(name = "travel_id")
    @JsonBackReference
    private MyTour travel;
    private String tip;

    private int stayDuration;

    public void update(ScheduleCreateRequest request) {
        this.date = request.getDate();
        this.dayDescription = request.getDayDescription();
        this.timeSlot = request.getTimeSlot();
        this.title = request.getTitle();
        this.tag = request.getTag();
        this.attributeTitle = request.getAttributeTitle();
        this.location = request.getLocation();
        this.latitude = request.getLatitude();
        this.longitude = request.getLongitude();
        this.memo = request.getMemo();
        this.tip = request.getTip();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TravelSchedule that = (TravelSchedule) o;
        return this.id != null && this.id.equals(that.getId());
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(this.id);
    }
}
