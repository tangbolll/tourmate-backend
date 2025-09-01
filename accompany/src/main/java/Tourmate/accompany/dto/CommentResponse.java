package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Comment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentResponse {
    private Long id;
    private Long userId;
    private String userNickname;
    private String authorProfileImage;
    private String content;
    private LocalDateTime createdAt;
    private boolean isHostComment;
    private List<CommentResponse> replies;

    public CommentResponse(Comment comment) {
        this.id = comment.getId();
        this.userId = comment.getAuthor().getUserId();
        this.userNickname = comment.getAuthor().getNickname();
        this.authorProfileImage = comment.getAuthor().getProfileImage();
        this.content = comment.getContent();
        this.createdAt = comment.getCreatedAt();
        this.isHostComment = comment.isHostComment();
        this.replies = comment.getReplies().stream()
                .map(CommentResponse::new)
                .collect(Collectors.toList());
    }
}
