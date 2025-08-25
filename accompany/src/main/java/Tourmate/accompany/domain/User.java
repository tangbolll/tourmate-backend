package Tourmate.accompany.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore; // 👈 import 추가

@Setter
@Getter
@Entity
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(unique = true)
    private Long kakaoId;

    @Column(unique = true)
    private String email;

    @Column(unique = true)
    private String nickname;

    @Column(unique = true)
    private String phoneNumber;

    

    @ElementCollection
    @Size(max = 4)
    private List<String> tags;

    private String password;
    private String firstname;
    private String lastname;
    private String gender;
    private LocalDateTime registrationDate;
    private Long age;
    private String profileImage;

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
//     @ManyToMany(mappedBy = "users", fetch = FetchType.EAGER) // ChatRoom의 'users' 필드를 매핑
//     @JsonIgnore
//     private Set<ChatRoom> chatRooms = new HashSet<>();

//     public void addChatRoom(ChatRoom chatRoom) {
//         this.chatRooms.add(chatRoom);
//         chatRoom.getUsers().add(this);

    public User() {
        // 기본 생성자
    }

    public User(Long kakaoId, String nickname, String email, String profileImage) {
        this.kakaoId = kakaoId;
        this.nickname = nickname;
        this.email = email;
        this.profileImage = profileImage;
        this.registrationDate = LocalDateTime.now();
    }

    // General registration constructor
    public User(String password, String email, String nickname, String phoneNumber,
                String firstname, String lastname, String gender, Long age, String profileImage,
                List<String> tags, List<String> preference) {
        this.password = password;
        this.email = email;
        this.nickname = nickname;
        this.phoneNumber = phoneNumber;
        this.firstname = firstname;
        this.lastname = lastname;
        this.gender = gender;
        this.age = age;
        this.profileImage = profileImage;
        this.tags = tags;
        this.preference = preference;
        this.registrationDate = LocalDateTime.now();

    }
}
