package site.davidhebert.page_frame;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Starts a throwaway PostgreSQL in Docker for the tests.
 *
 * @ServiceConnection tells Spring Boot to point the DataSource at this container
 * (URL, username, password), so no datasource properties are needed in tests.
 * Spring caches the application context between test classes, so the container
 * is started once and shared by every integration test in the run.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
        // Same major version as production, so Flyway and Hibernate are checked against the real thing
        return new PostgreSQLContainer(DockerImageName.parse("postgres:18"));
    }
}
