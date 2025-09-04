package Tourmate.accompany.domain;

import Tourmate.accompany.dto.PostcardImageType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

    // 공개 범위가 1일 때만 필요한 변수들
    private String title;
    private LocalDate startDate;
    private LocalDate endDate;
    private String location;  // 위치 필드 추가

    private String content;
    private String imageUrl;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private boolean isFavorite;
    private int scrapCount;
    private int likeCount;
    private int publicScope = 0;

    private int reportCount=0;
    private boolean isBlocked = false;

    @OneToMany(mappedBy = "postcard", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PostcardLike> likes = new ArrayList<>();

    @OneToMany(mappedBy = "postcard", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PostcardScrap> scraps = new ArrayList<>();


    // 팩토리 메서드
    public static Postcard createPostcard(User user, PostcardFolder folder, String content, String imageUrl, Long postcardType) {
        Postcard postcard = new Postcard();
        postcard.user = user;
        postcard.folder = folder;
        postcard.content = content;
        postcard.imageUrl = imageUrl;
        postcard.createdAt = LocalDateTime.now();
        postcard.updatedAt = LocalDateTime.now();
        postcard.scrapCount = 0;
        postcard.likeCount = 0;
        postcard.postcardType = postcardType;

        return postcard;
    }

    // 공개범위 변경 시 처리 메서드
    public boolean togglePublicScope() {
        this.publicScope = (this.publicScope == 0) ? 1 : 0;
        return this.publicScope == 1;
    }

    // 공개범위 변경 시 설정
    public void setPublicDetails(String title, LocalDate startDate, LocalDate endDate, String location) {
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
        this.location = location;
    }

    // 엽서 뒷면 타입 이미지 URL 반환
    public String getTypeImageUrl() {
        return PostcardImageType.fromCode(this.postcardType).getImageUrl();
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

    public void incrementReportCount() {
        this.reportCount++;
    }

    public void changeStatusToBlocked() {
        this.isBlocked = true;
    }
}
