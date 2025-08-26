package Tourmate.accompany.repository;

import Tourmate.accompany.domain.Inquiry;
import Tourmate.accompany.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {
    List<Inquiry> findByUser(User user);
}
