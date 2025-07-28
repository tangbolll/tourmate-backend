package Tourmate.accompany.dto;

import lombok.Data;

@Data
public class CommentCreateRequest {
    private Long id;
    private Long userId;
    private String content;
    private Long parentCommentId; // 답글인 경우 부모 댓글 ID
}
