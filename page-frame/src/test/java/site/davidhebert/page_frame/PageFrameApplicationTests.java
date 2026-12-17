package site.davidhebert.page_frame;

import org.junit.jupiter.api.Test;

/**
 * Starts the whole application against a fresh PostgreSQL.
 * This proves that Flyway's migrations run cleanly and that every entity
 * matches the resulting schema (ddl-auto=validate fails startup otherwise).
 */
@IntegrationTest
class PageFrameApplicationTests {

    @Test
    void contextLoads() {
    }
}
