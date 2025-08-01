package Tourmate.accompany.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PostcardFolder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    private String title;
    private LocalDate startDate;
    private LocalDate endDate;

    @OneToMany(mappedBy = "folder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Postcard> postcards = new ArrayList<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static PostcardFolder createPostcardFolder(User user, String title, LocalDate startDate, LocalDate endDate) {
        PostcardFolder postcardFolder = new PostcardFolder();
        postcardFolder.user = user;
        postcardFolder.title = title;
        postcardFolder.startDate = startDate;
        postcardFolder.endDate = endDate;
        postcardFolder.createdAt = LocalDateTime.now();
        postcardFolder.updatedAt = LocalDateTime.now();
        return postcardFolder;
    }
    public void updatePostcardFolder(String title, LocalDate startDate, LocalDate endDate) {
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
        this.updatedAt = LocalDateTime.now();
    }
}
