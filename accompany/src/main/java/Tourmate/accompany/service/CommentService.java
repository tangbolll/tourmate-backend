package Tourmate.accompany.service;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.Comment;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.CommentCreateRequest;
import Tourmate.accompany.dto.CommentResponse;
import Tourmate.accompany.repository.AccompanyRepository;
import Tourmate.accompany.repository.CommentRepository;
import Tourmate.accompany.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final AccompanyRepository accompanyRepository;

    public CommentService(CommentRepository commentRepository, UserRepository userRepository, AccompanyRepository accompanyRepository) {
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.accompanyRepository = accompanyRepository;
    }

    public CommentResponse createComment(Long accompanyId, CommentCreateRequest request) {
        User author = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Accompany accompany = accompanyRepository.findById(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("Accompany not found"));

        Comment parentComment = null;
        if (request.getParentCommentId() != null) {
            parentComment = commentRepository.findById(request.getParentCommentId())
                    .orElseThrow(() -> new IllegalArgumentException("Parent comment not found"));
        }

        boolean isHostComment = accompany.getHost().getUserId().equals(author.getUserId());

        System.out.println("DEBUG: Accompany Host ID: " + accompany.getHost().getUserId());
        System.out.println("DEBUG: Comment Author ID: " + author.getUserId());
        System.out.println("DEBUG: isHostComment: " + isHostComment);

        Comment comment = Comment.builder()
                .content(request.getContent())
                .author(author)
                .accompany(accompany)
                .parentComment(parentComment)
                .isHostComment(isHostComment)
                .build();

        Comment savedComment = commentRepository.save(comment);

        // 부모 댓글이 있다면 답글 리스트에 추가
        if (parentComment != null) {
            parentComment.addReply(savedComment);
            commentRepository.save(parentComment); // 부모 댓글 업데이트
        }

        return new CommentResponse(savedComment);
    }

    public List<CommentResponse> getCommentsByAccompanyId(Long accompanyId) {
        Accompany accompany = accompanyRepository.findById(accompanyId)
                .orElseThrow(() -> new IllegalArgumentException("Accompany not found"));

        List<Comment> rootComments = commentRepository.findRootCommentsByAccompany(accompany);

        return rootComments.stream()
                .map(CommentResponse::new)
                .collect(Collectors.toList());
    }

    // 댓글 수정 (필요시 구현)
    /*
    public CommentResponse updateComment(Long commentId, String newContent) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        comment.setContent(newContent);
        return new CommentResponse(commentRepository.save(comment));
    }
    */

    // 댓글 삭제 (필요시 구현)
    /*
    public void deleteComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        commentRepository.delete(comment);
    }
    */
}
