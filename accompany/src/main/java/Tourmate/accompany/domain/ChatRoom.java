package Tourmate.accompany.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import Tourmate.accompany.domain.User;

@Entity
@Getter
@Setter
@Table(name = "chat_room",
        uniqueConstraints = @UniqueConstraint(columnNames = "accompany_id")) // 유니크 제약조건 추가
public class ChatRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String roomName;
    private LocalDateTime createdAt;
    private boolean active = true;

    @OneToMany(mappedBy = "chatRoom", cascade = CascadeType.ALL)
    private List<ChatMessage> messages = new ArrayList<>();


    // 유니크 제약조건
    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "accompany_id", unique = true) // JoinColumn 레벨에서도 unique 설정
    private Accompany accompany;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "participant_chat",
            joinColumns = @JoinColumn(name = "chatroom_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> users = new HashSet<>();

    // 관계 편의 메서드
    public void addUser(User user) {
        this.users.add(user);
        // ✅ getChatRooms()를 사용하도록 변경
        if (!user.getChatRooms().contains(this)) {
            user.getChatRooms().add(this);
        }
    }
}

