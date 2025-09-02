package Tourmate.accompany.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


import Tourmate.accompany.dto.UserResponse; // from chat

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString; // Added
import com.fasterxml.jackson.annotation.JsonIgnore; 

import org.hibernate.annotations.BatchSize; // Added for @BatchSize

import com.fasterxml.jackson.annotation.JsonIgnoreProperties; // Added for @JsonIgnoreProperties

@Entity
@Getter
@Setter
@JsonIgnoreProperties({"chatRoom"}) // Ignore chatRoom during serialization
public class Accompany {
    @Override
    public String toString() {
        return "Accompany{"
               + "id=" + id + 
               ", location='" + location + "'" + 
               ", title='" + title + "'" + 
               ", gender='" + gender + "'" + 
               ", maxRecruit=" + maxRecruit + 
               ", meetPlace='" + meetPlace + "'" + 
               ", postDate=" + postDate + 
               ", updateDate=" + updateDate + 
               ", views=" + views + 
               ", recStartDate=" + recStartDate + 
               ", recEndDate=" + recEndDate + 
               ", tripStartDate=" + tripStartDate + 
               ", tripEndDate=" + tripEndDate + 
               ", intro='" + intro + "'" + 
               ", likeCount=" + getLikeCount() + 
               ", status=" + status + 
               ", ageGroup=" + ageGroup + 
               ", imageUrls=" + imageUrls + 
               ", category=" + category + 
               ", tag=" + tag + 
               // host, participants, applicants, likes, comments는 순환 참조 또는 지연 로딩 문제로 제외
               "}";
    }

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
    
    public int getLikeCount() {
        return likes.size();
    }

    public void incrementViews() {
        this.views++;
    }

    @Enumerated(EnumType.STRING)
    private AccompanyStatus status; // 동행 상태 (RECRUITING, COMPLETED, CLOSED)

    @ElementCollection(fetch = FetchType.EAGER)
    private Set<String> ageGroup;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "accompany_image_urls",
        joinColumns = @JoinColumn(name = "accompany_id")
    )
    @OrderColumn(name = "image_order") // 추가
    @Column(name = "image_urls") 
    private List<String> imageUrls = new ArrayList<>();
    private String mainImageUrl;

    @ElementCollection(fetch = FetchType.EAGER)
    private Set<String> category = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @OrderColumn(name = "tag_order")
    private List<String> tag = new ArrayList<>();

    //host - 이미 @JsonBackReference가 있어서 OK
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "host_id")
    @JsonIgnore
    private User host;

    //participants - JSON에서 제외 (순환 참조 방지)
    @ManyToMany(mappedBy = "accompanyList")
    @JsonIgnore

    @BatchSize(size = 100)
    private Set<User> participants = new HashSet<>();

    //applicant - JSON에서 제외 (순환 참조 방지)
    @ManyToMany(mappedBy = "applyList")
    @JsonIgnore
    @BatchSize(size = 100)
    private Set<User> applicants = new HashSet<>();

    // ChatRoom for this Accompany - JSON에서 제외 (순환 참조 방지)
    @OneToOne(mappedBy = "accompany", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore

    private ChatRoom chatRoom;

    // 좋아요 - JSON에서 제외 (성능상 이유)
    @OneToMany(mappedBy = "accompany", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @BatchSize(size = 100)
    private List<AccompanyLike> likes = new ArrayList<>();

    // 코멘트 - JSON에서 제외 (성능상 이유)
    @OneToMany(mappedBy = "accompany", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @BatchSize(size = 100)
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