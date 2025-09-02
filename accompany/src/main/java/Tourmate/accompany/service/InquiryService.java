package Tourmate.accompany.service;

import Tourmate.accompany.domain.Inquiry;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.InquiryCreateRequest;
import Tourmate.accompany.dto.InquiryDto;
import Tourmate.accompany.dto.InquiryAnswerRequest;
import Tourmate.accompany.repository.InquiryRepository;
import Tourmate.accompany.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import Tourmate.accompany.domain.InquiryStatus;

@Service
@RequiredArgsConstructor
@Transactional
public class InquiryService {

    private final InquiryRepository inquiryRepository;
    private final UserRepository userRepository;

    public List<InquiryDto> getInquiries(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("Invalid user."));
        List<Inquiry> inquiries = inquiryRepository.findByUser(user);
        return inquiries.stream().map(InquiryDto::new).collect(Collectors.toList());
    }

    public void createInquiry(InquiryCreateRequest request, String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("Invalid user."));
        Inquiry inquiry = new Inquiry(user, request.getType(), request.getContent());
        inquiryRepository.save(inquiry);
    }

    public InquiryDto getInquiryById(Long id, String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid user."));
        Inquiry inquiry = inquiryRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Inquiry not found."));

        if (!inquiry.getUser().equals(user)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized access to inquiry.");
        }
        return new InquiryDto(inquiry);
    }

    public void answerInquiry(InquiryAnswerRequest request) {
        Inquiry inquiry = inquiryRepository.findById(request.getInquiryId())
                .orElseThrow(() -> new IllegalArgumentException("Inquiry not found."));

        inquiry.setAnswerContent(request.getAnswerContent());
        inquiry.setAnsweredAt(LocalDateTime.now());
        inquiry.setStatus(InquiryStatus.ANSWERED);
        inquiryRepository.save(inquiry);
    }
}
