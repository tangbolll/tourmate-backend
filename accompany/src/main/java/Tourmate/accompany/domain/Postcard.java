package Tourmate.accompany.domain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Postcard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "postcard_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mytour_id")
    private MyTour myTour;

    private String title;
    private String content;
    private String imageUrl;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static Postcard createPostcard(User user, MyTour myTour, String title, String content, String imageUrl) {
        Postcard postcard = new Postcard();
        postcard.user = user;
        postcard.myTour = myTour;
        postcard.title = title;
        postcard.content = content;
        postcard.imageUrl = imageUrl;
        postcard.createdAt = LocalDateTime.now();
        postcard.updatedAt = LocalDateTime.now();
        return postcard;
    }

    public void updatePostcard(String title, String content, String imageUrl) {
        this.title = title;
        this.content = content;
        this.imageUrl = imageUrl;
        this.updatedAt = LocalDateTime.now();
    }
}
