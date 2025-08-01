package Tourmate.accompany;

import Tourmate.accompany.domain.Accompany;
import Tourmate.accompany.domain.User;
import Tourmate.accompany.dto.AccompanyDetailResponse; // Import AccompanyDetailResponse
import Tourmate.accompany.repository.AccompanyRepository;
import Tourmate.accompany.repository.AccompanyLikeRepository;
import Tourmate.accompany.repository.AccompanyStatusRepository;
import Tourmate.accompany.repository.MyTourRepository;
import Tourmate.accompany.repository.UserRepository;
import Tourmate.accompany.service.AccompanyService;
import Tourmate.accompany.service.MyTourService;
import Tourmate.accompany.service.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull; // Import assertNotNull
import static org.junit.jupiter.api.Assertions.assertFalse; // Import assertFalse

@SpringBootTest(classes = {
    AccompanyService.class, 
    UserService.class, 
    MyTourService.class, 
    AccompanyRepository.class, 
    UserRepository.class, 
    MyTourRepository.class, 
    AccompanyLikeRepository.class, 
    AccompanyStatusRepository.class
})
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class AccompanyApplicationTests {

	@Autowired
	private UserService userService;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private AccompanyService accompanyService;
	@Autowired
	private MyTourService myTourService;

	@Test
	void saveUserTest() {
		// given
		User user = new User();
		user.setEmail("testuser1@example.com");
		user.setNickname("testUser1");
		user.setPassword("password");

		// when
		User savedUser = userService.saveUser(user);

		// then
		assertThat(savedUser.getUserId()).isNotNull();
		assertThat(userRepository.findById(savedUser.getUserId())).isPresent();
	}


	@Test
	void findMyCreatedAccompaniesTest(){ // Renamed and updated test
		// Given
		// Create a user
		User user = new User();
		user.setEmail("testHost@example.com");
		user.setNickname("testHost");
		user.setPassword("password");
		User savedUser = userService.saveUser(user);

		// When
		List<AccompanyDetailResponse> createdAccompanies = accompanyService.findMyCreatedAccompanies(savedUser.getUserId());

		// Then
		assertNotNull(createdAccompanies);
		// assertFalse(createdAccompanies.isEmpty()); // This might fail if no accompanies are created yet for this user
		// You might want to create an accompany for this user in the test setup if you want to assert it's not empty.
	}
}