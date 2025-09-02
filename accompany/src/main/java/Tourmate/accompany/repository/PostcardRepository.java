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

    Page<Postcard> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // "PublicScope를 기준, 생성일(CreatedAt) 기준 내림차순으로 정렬
    Page<Postcard> findAllByPublicScopeOrderByCreatedAtDesc(int publicScope, Pageable pageable);

}
