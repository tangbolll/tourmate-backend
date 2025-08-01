package Tourmate.accompany.repository;

import Tourmate.accompany.domain.Postcard;
import Tourmate.accompany.domain.PostcardFolder;
import Tourmate.accompany.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostcardRepository extends JpaRepository<Postcard, Long> {
    List<Postcard> findByFolder(PostcardFolder folder);
    List<Postcard> findByUserAndIsFavoriteTrue(User user);
    List<Postcard> findByUser(User user);
    List<Postcard> findByFolderId(Long folderId);

    List<Postcard> findByMyTourId(Long tourId);

    Page<Postcard> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
