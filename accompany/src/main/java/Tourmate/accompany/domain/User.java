package Tourmate.accompany.domain;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore; // 👈 import 추가
import org.hibernate.annotations.BatchSize; // Added for @BatchSize

@Setter
@Getter
@Entity
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(unique = true)
    private String email;

    @Column(unique = true)
    private String nickname;

    private String phoneNumber;

    @ElementCollection(fetch = FetchType.EAGER)
    @Size(max = 4)
    @OrderColumn(name = "tags_order") // 추가
    private List<String> tags;

    private String password;
    private String firstname;
    private String lastname;
    private String gender;
    private LocalDate dob; // Added dob field
    private LocalDateTime registrationDate;
    private Long age;
    private String profileImage;

    private boolean marketingConsent;
    private String travelStyle;

    @ElementCollection
    private List<String> preference;

    @ElementCollection
    private List<Long> favoriteTourId;

    //관계 나중에 설정
    // 동행 모집(호스트)
    @OneToMany(mappedBy = "host")
    @JsonIgnore
    private List<Accompany> accompanies;

    //accompany participants
    @ManyToMany
    @JoinTable(
            name = "participant_accompany",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "accompany_id")
    )
    @JsonIgnore
    private Set<Accompany> accompanyList = new HashSet<>();


    //accompany applicant
    @ManyToMany
    @JoinTable(
            name = "applicant_accompany",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "accompany_id")
    )
    @JsonIgnore
    private Set<Accompany> applyList = new HashSet<>();

    @OneToMany(mappedBy = "sender")
    @JsonIgnore
    private List<ChatMessage> messages = new ArrayList<>();

    // 내 여행 owner
    @OneToMany(mappedBy = "owner")
    private List<MyTour> myOwnTour;

    // 내 여행 participant
    @ManyToMany
    @JoinTable(
            name = "participant_myTour",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "myTour_id")
    )
    private List<MyTour> myTourParticipant = new ArrayList<>();

// chat
    @ManyToMany(mappedBy = "users", fetch = FetchType.LAZY) // ChatRoom의 'users' 필드를 매핑
    @JsonIgnore
    @BatchSize(size = 100) // Added for batch fetching
    private Set<ChatRoom> chatRooms = new HashSet<>();

    public void addChatRoom(ChatRoom chatRoom) {
        this.chatRooms.add(chatRoom);
        chatRoom.getUsers().add(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        // userId가 null이 아닐 경우 userId를 기준으로 비교
        return userId != null && userId.equals(user.userId);
    }

    @Override
    public int hashCode() {
        // userId를 기준으로 해시코드 생성
        return getClass().hashCode();
    }


    public User() {
        // 기본 생성자
    }

    // General registration constructor
    public User(String password, String email, String nickname, String phoneNumber,
                String firstname, String lastname, String gender, LocalDate dob, Long age, String profileImage,
                List<String> tags, List<String> preference, boolean marketingConsent, String travelStyle) {
        this.password = password;
        this.email = email;
        this.nickname = nickname;
        this.phoneNumber = phoneNumber;
        this.firstname = firstname;
        this.lastname = lastname;
        this.gender = gender;
        this.dob = dob; // Assigned dob
        this.age = age;
        this.profileImage = profileImage;
        this.tags = tags;
        this.preference = preference;
        this.marketingConsent = marketingConsent;
        this.travelStyle = travelStyle;
        this.registrationDate = LocalDateTime.now();

    }
}
