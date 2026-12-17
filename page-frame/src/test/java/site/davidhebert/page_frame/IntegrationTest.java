package site.davidhebert.page_frame;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Marks a test that runs the real application against a real PostgreSQL (Testcontainers).
 *
 * POSTGRES_PASSWORD is only set so the ${POSTGRES_PASSWORD} placeholder in
 * application.properties resolves; the actual connection comes from the container.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(properties = "POSTGRES_PASSWORD=unused-in-tests")
@Import(TestcontainersConfiguration.class)
public @interface IntegrationTest {
}
