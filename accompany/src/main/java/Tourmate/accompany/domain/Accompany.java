package Tourmate.accompany.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import Tourmate.accompany.domain.ChatRoom;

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
    
    private int likeCount = 0;

    public void incrementViews() {
        this.views++;
    }

    @Enumerated(EnumType.STRING)
    private AccompanyStatus status; // 동행 상태 (RECRUITING, COMPLETED, CLOSED)

    @ElementCollection
    private Set<String> ageGroup;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "accompany_image_urls",
        joinColumns = @JoinColumn(name = "accompany_id")
    )
    @Column(name = "image_urls") 
    private Set<String> imageUrls = new HashSet<>();

    @ElementCollection
    private Set<String> category = new HashSet<>();

    @ElementCollection
    private Set<String> tag = new HashSet<>();

    //host - 이미 @JsonBackReference가 있어서 OK
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "host_id")
    @JsonBackReference
    private User host;

    //participants - JSON에서 제외 (순환 참조 방지)
    @ManyToMany(mappedBy = "accompanyList")
    @JsonIgnore  // 추가: JSON 직렬화에서 제외
    private Set<User> participants = new HashSet<>();

    //applicant - JSON에서 제외 (순환 참조 방지)
    @ManyToMany(mappedBy = "applyList")
    @JsonIgnore  // 추가: JSON 직렬화에서 제외
    private Set<User> applicants = new HashSet<>();

    // ChatRoom for this Accompany - JSON에서 제외 (순환 참조 방지)
    @OneToOne(mappedBy = "accompany", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore  // 추가: JSON 직렬화에서 제외
    private ChatRoom chatRoom;

    // 좋아요 - JSON에서 제외 (성능상 이유)
    @OneToMany(mappedBy = "accompany", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore  // 추가: JSON 직렬화에서 제외
    private List<AccompanyLike> likes = new ArrayList<>();

    // 코멘트 - JSON에서 제외 (성능상 이유)
    @OneToMany(mappedBy = "accompany", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore  // 추가: JSON 직렬화에서 제외
    private List<Comment> comments = new ArrayList<>();

    // // 신청 상태 연관관계
    // @OneToMany(mappedBy = "accompany", cascade = CascadeType.ALL, orphanRemoval = true)
    // private List<AccompanyStatus> applicationStatuses = new ArrayList<>();

    public enum AccompanyStatus { // Add this enum
        RECRUITING, // 모집중
        COMPLETED,  // 모집완료 (마감)
        CLOSED      // 종료 (여행 기간이 끝났을 때)
    }
}