package Tourmate.accompany.dto;

import lombok.Data;

@Data
public class InquiryAnswerRequest {
    private Long inquiryId;
    private String answerContent;
}
