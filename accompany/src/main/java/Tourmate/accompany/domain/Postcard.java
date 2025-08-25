package Tourmate.accompany.domain;

import Tourmate.accompany.dto.PostcardImageType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;

import java.time.LocalDate;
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
    @JoinColumn(name = "folder_id")
    private PostcardFolder folder;

    private Long postcardType;

    // 아래 3개 변수는 공유엽서(isFavorite == True)일 때만 필요
    private String title;
    private LocalDate startDate;
    private LocalDate endDate;

    private String content;
    private String imageUrl;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private boolean isFavorite;
    private int scrapCount; // 스크랩 횟수 추가
    private int likeCount; // 좋아요 횟수 추가

    public static Postcard createPostcard(User user, PostcardFolder folder, String content, String imageUrl, Long postcardType) {
        Postcard postcard = new Postcard();
        postcard.user = user;
        postcard.folder = folder;
        postcard.content = content;
        postcard.imageUrl = imageUrl;
        postcard.createdAt = LocalDateTime.now();
        postcard.updatedAt = LocalDateTime.now();
        postcard.scrapCount = 0; // 초기값 설정
        postcard.likeCount = 0;  // 초기값 설정
        postcard.postcardType = postcardType; // ★ 추가

        return postcard;
    }
    //엽서 뒷면 타입 반환
    public String getTypeImageUrl() {
        return PostcardImageType.fromCode(this.postcardType).getImageUrl();
    }


    // 즐겨찾기
    public void toggleFavorite() {
        this.isFavorite = !this.isFavorite;
        this.updatedAt = LocalDateTime.now();
    }

    public void updatePostcard(String title, LocalDate startDate, LocalDate endDate, String content, String imageUrl, Long postcardType) {
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
        this.content = content;
        this.imageUrl = imageUrl;
        this.postcardType = postcardType;
        this.updatedAt = LocalDateTime.now();
    }

    public void incrementScrapCount() {
        this.scrapCount++;
    }

    public void decrementScrapCount() {
        if (this.scrapCount > 0) {
            this.scrapCount--;
        }
    }

    public void incrementLikeCount() {
        this.likeCount++;
    }

    public void decrementLikeCount() {
        if (this.likeCount > 0) {
            this.likeCount--;
        }
    }
}
