package Tourmate.accompany.repository;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AccompanyRepository extends JpaRepository<Accompany,Long> {
    Accompany findByTitle(String title);

    List<Accompany> findByTitleLike(String title);
    List<Accompany> findByHost(User host);
}
