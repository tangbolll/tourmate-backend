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

    @ElementCollection
    @Size(max = 4)
    private List<String> tags;

    private String password;
    private String firstname;
    private String lastname;
    private String gender;
    private LocalDate dob; // Added dob field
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
    @JsonManagedReference
    private List<Accompany> accompanies;

    //accompany participants
    @ManyToMany
    @JoinTable(
            name = "participant_accompany",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "accompany_id")
    )
    private Set<Accompany> accompanyList = new HashSet<>();


    //accompany applicant
    @ManyToMany
    @JoinTable(
            name = "applicant_accompany",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "accompany_id")
    )
    private Set<Accompany> applyList = new HashSet<>();


    //chatroom participants
    @ManyToMany
    @JoinTable(
            name = "participant_chat",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "chatroom_id")
    )
    private List<ChatRoom> chatRoomList = new ArrayList<>();

    @OneToMany(mappedBy = "sender")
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

    public User() {
        // 기본 생성자
    }

    // General registration constructor
    public User(String password, String email, String nickname, String phoneNumber,
                String firstname, String lastname, String gender, LocalDate dob, Long age, String profileImage,
                List<String> tags, List<String> preference) {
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
        this.registrationDate = LocalDateTime.now();
    }
}