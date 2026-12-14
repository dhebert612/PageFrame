package site.davidhebert.page_frame;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Starts the whole application. That needs a real PostgreSQL database (and the
 * POSTGRES_PASSWORD variable), so it can't run in CI yet.
 * Re-enable it once the tests start their own database with Testcontainers.
 */
@Disabled("Needs a running PostgreSQL — re-enable with Testcontainers")
@SpringBootTest
class PageFrameApplicationTests {

	@Test
	void contextLoads() {
	}

}
