package Tourmate.accompany.controller;

import Tourmate.accompany.dto.InquiryCreateRequest;
import Tourmate.accompany.dto.InquiryDto;
import Tourmate.accompany.dto.InquiryAnswerRequest;
import Tourmate.accompany.service.InquiryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/inquiries")
public class InquiryController {

    private final InquiryService inquiryService;

    @GetMapping
    public ResponseEntity<List<InquiryDto>> getInquiries(Authentication authentication) {
        return ResponseEntity.ok(inquiryService.getInquiries(authentication.getName()));
    }

    @PostMapping
    public ResponseEntity<Void> createInquiry(@RequestBody InquiryCreateRequest request, Authentication authentication) {
        inquiryService.createInquiry(request, authentication.getName());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<InquiryDto> getInquiryById(@PathVariable Long id, Authentication authentication) {
        return ResponseEntity.ok(inquiryService.getInquiryById(id, authentication.getName()));
    }

    @PutMapping("/answer")
    public ResponseEntity<Void> answerInquiry(@RequestBody InquiryAnswerRequest request) {
        inquiryService.answerInquiry(request);
        return ResponseEntity.ok().build();
    }
}
