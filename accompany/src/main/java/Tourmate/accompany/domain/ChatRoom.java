package Tourmate.accompany.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
public class ChatRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String roomName;
    private LocalDateTime createdAt;
    private boolean active = true;

    @OneToMany(mappedBy = "chatRoom", cascade = CascadeType.ALL)
    private List<ChatMessage> messages = new ArrayList<>();

    //chatroom user

    @ManyToMany(mappedBy = "chatRoomList")
    private List<User> users = new ArrayList<>();

    //Accompany
    @OneToOne(mappedBy = "chatRoom", fetch = FetchType.LAZY)
    private Accompany accompany;
}
