package Tourmate.accompany;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.repository.AccompanyRepository;
import Tourmate.accompany.repository.UserRepository;
import Tourmate.accompany.service.AccompanyService;
import Tourmate.accompany.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
@Transactional
public class AccompanyApplicationTests {

	@Autowired
	private UserService userService;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private AccompanyService accompanyService;

	@Test
	void saveUserTest() {
		// given
		User user = new User();
		user.setNickname("testUser1");
		user.setPassword("password");

		// when
		User savedUser = userService.saveUser(user);

		// then
		assertThat(savedUser.getUserId()).isNotNull();
		assertThat(userRepository.findById(savedUser.getUserId())).isPresent();
	}


	@Test
	void readDatabaseTest(){
		//findParticipatingAccompanies
		List<Accompany> testList = accompanyService.findByCreatedUserId(2L);

		System.out.println(testList.size());

	}
}
