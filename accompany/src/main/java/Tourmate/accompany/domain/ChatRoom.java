package Tourmate.accompany.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class ChatRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String roomName;
    private LocalDateTime createdAt;
    private boolean active = true;

    @OneToOne
    @JoinColumn(name = "accompany_id")
    private Accompany accompany;

    @OneToMany(mappedBy = "chatRoom", cascade = CascadeType.ALL)
    private List<ChatMessage> messages = new ArrayList<>();

    public ChatRoom() {
        this.createdAt = LocalDateTime.now();
    }

    public ChatRoom(Accompany accompany) {
        this.roomName = accompany.getTitle();
        this.accompany = accompany;
        this.createdAt = LocalDateTime.now();
    }

    public List<Long> getChatParticipants() {
        return accompany != null ? accompany.getMember() : new ArrayList<>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRoomName() {
        return roomName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Accompany getAccompany() {
        return accompany;
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void updateActiveStatus() {
        if (accompany != null && accompany.getTravelEndDate() != null) {
            if (accompany.getTravelEndDate().isBefore(LocalDateTime.now().toLocalDate())) {
                this.active = false;
            } else {
                this.active = true;
            }
        }
    }
}
