package Tourmate.accompany.repository;

import Tourmate.accompany.domain.Postcard;
import Tourmate.accompany.domain.PostcardFolder;
import Tourmate.accompany.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostcardFolderRepository extends JpaRepository<PostcardFolder, Long> {
    List<PostcardFolder> findByUser(User user);
}
