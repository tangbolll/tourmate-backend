package Tourmate.accompany;

import Tourmate.accompany.repository.MemoryAccompanyRepository;
import Tourmate.accompany.service.AccompanyService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AccompanyApplicationTests {


	AccompanyService accompanyService;
	MemoryAccompanyRepository accompanyRepository;

	@BeforeEach
	public void beforeEach(){
		accompanyRepository = new MemoryAccompanyRepository();
		accompanyService = new AccompanyService(accompanyRepository);
	}

	@AfterEach
	public void afterEach(){
		accompanyRepository.clearStore();
	}

	@Test
	void contextLoads() {
	}

}
