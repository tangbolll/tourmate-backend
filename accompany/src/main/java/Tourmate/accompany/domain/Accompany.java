package Tourmate.accompany.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Accompany {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String location;
    private String title;
    private String gender;


    private long maxRecruit;


    private String meetPlace;
    private LocalDateTime postDate;
    private LocalDateTime updateDate;
    private long views;
    private LocalDate recStartDate;
    private LocalDate recEndDate;
    private LocalDate tripStartDate;
    private LocalDate tripEndDate;
    private String intro;
    
    @Column(columnDefinition = "INT DEFAULT 0")
    private int liked = 0;



    @ElementCollection
    private List<String> comment;

    @ElementCollection
    private List<String> ageGroup;

    @ElementCollection
    private List<String> imageUrls;

    @ElementCollection
    private List<String> category;

    @ElementCollection
    private List<String> tag;

    //관계 나중에 설정

    //host
    @ManyToOne
    @JoinColumn(name = "host_id")
    @JsonBackReference
    private User host;


    //participants
    @ManyToMany(mappedBy = "accompanyList")
    private List<User> participants = new ArrayList<>();


    //applicant
    @ManyToMany(mappedBy = "applyList")
    private List<User> applicants = new ArrayList<>();


    @OneToOne
    @JoinColumn(name = "chatroom_id")
    private ChatRoom chatRoom;

}