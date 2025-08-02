package Tourmate.accompany.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "postcard_like")
public class PostcardLike {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "postcard_like_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "postcard_id")
    private Postcard postcard;

    private LocalDateTime createdAt;

    public static PostcardLike createPostcardLike(User user, Postcard postcard) {
        PostcardLike postcardLike = new PostcardLike();
        postcardLike.user = user;
        postcardLike.postcard = postcard;
        postcardLike.createdAt = LocalDateTime.now();
        return postcardLike;
    }
}
