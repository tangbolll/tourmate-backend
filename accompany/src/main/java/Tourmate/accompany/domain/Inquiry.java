package Tourmate.accompany.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Inquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inquiry_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private String type;
    private String content;
    private String answerContent;
    private LocalDateTime createdAt;
    private LocalDateTime answeredAt;
    @Enumerated(EnumType.STRING)
    private InquiryStatus status;

    public Inquiry(User user, String type, String content) {
        this.user = user;
        this.type = type;
        this.content = content;
        this.createdAt = LocalDateTime.now();
        this.status = InquiryStatus.PENDING;
    }
}
