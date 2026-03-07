package xroigmartin.test_ia_develop;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import xroigmartin.test_ia_develop.config.TestcontainersConfiguration;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class TestIaDevelopApplicationTests {

	@Test
	void contextLoads() {
	}

}
