package Tourmate.accompany.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "postcard_scrap")
public class PostcardScrap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "postcard_scrap_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "postcard_id")
    private Postcard postcard;

    private LocalDateTime createdAt;

    public static PostcardScrap createPostcardScrap(User user, Postcard postcard) {
        PostcardScrap postcardScrap = new PostcardScrap();
        postcardScrap.user = user;
        postcardScrap.postcard = postcard;
        postcardScrap.createdAt = LocalDateTime.now();
        return postcardScrap;
    }
}
