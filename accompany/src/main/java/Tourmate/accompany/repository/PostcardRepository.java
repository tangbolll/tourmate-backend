package Tourmate.accompany.repository;

import Tourmate.accompany.domain.Postcard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostcardRepository extends JpaRepository<Postcard, Long> {

    List<Postcard> findByMyTourId(Long tourId);
}
