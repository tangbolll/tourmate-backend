package Tourmate.accompany.dto;

import Tourmate.accompany.domain.Inquiry;
import Tourmate.accompany.domain.InquiryStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class InquiryDto {

    private Long id;
    private String type;
    private String content;
    private String answerContent;
    private LocalDateTime createdAt;
    private LocalDateTime answeredAt;
    private InquiryStatus status;

    public InquiryDto(Inquiry inquiry) {
        this.id = inquiry.getId();
        this.type = inquiry.getType();
        this.content = inquiry.getContent();
        this.answerContent = inquiry.getAnswerContent();
        this.createdAt = inquiry.getCreatedAt();
        this.answeredAt = inquiry.getAnsweredAt();
        this.status = inquiry.getStatus();
    }
}
