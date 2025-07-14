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
    private java.util.Set<String> comment = new java.util.HashSet<>();

    @ElementCollection
    private java.util.Set<String> ageGroup;

    @ElementCollection
    private java.util.Set<String> imageUrls = new java.util.HashSet<>();

    @ElementCollection
    private java.util.Set<String> category = new java.util.HashSet<>();

    @ElementCollection
    private java.util.Set<String> tag = new java.util.HashSet<>();

    //관계 나중에 설정

    //host
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "host_id")
    @JsonBackReference
    private User host;


    //participants
    @ManyToMany(mappedBy = "accompanyList")
    private java.util.Set<User> participants = new java.util.HashSet<>();


    //applicant
    @ManyToMany(mappedBy = "applyList")
    private java.util.Set<User> applicants = new java.util.HashSet<>();


    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chatroom_id")
    private ChatRoom chatRoom;

}