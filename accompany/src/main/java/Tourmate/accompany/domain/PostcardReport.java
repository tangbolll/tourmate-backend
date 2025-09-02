package Tourmate.accompany.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PostcardReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "report_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "postcard_id", nullable = false)
    private Postcard postcard;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User reporter;

    @Column(nullable = false)
    private String reason;  // 신고 사유

    @Column(nullable = false)
    private LocalDateTime reportedAt;

    // 생성자 (팩토리 메서드)
    public static PostcardReport createReport(Postcard postcard, User reporter, String reason) {
        PostcardReport report = new PostcardReport();
        report.postcard = postcard;
        report.reporter = reporter;
        report.reason = reason;
        report.reportedAt = LocalDateTime.now();
        return report;
    }

}
