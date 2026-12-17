package site.davidhebert.page_frame.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.jayway.jsonpath.JsonPath;

import site.davidhebert.page_frame.IntegrationTest;

/**
 * The whole security setup end to end: real filters, real sessions, real PostgreSQL.
 * Each test registers fresh users (unique emails), so tests never depend on each other's data.
 */
@IntegrationTest
@AutoConfigureMockMvc
class AuthIntegrationTest {

    private static final String PASSWORD = "correct horse battery";

    @Autowired
    private MockMvc mockMvc;

    private static String uniqueEmail() {
        return "user-" + UUID.randomUUID() + "@example.com";
    }

    /** Registers a user and returns their logged-in session. */
    private MockHttpSession register(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email": "%s", "password": "%s", "displayName": "Reader" }
                                """.formatted(email, PASSWORD)))
                .andExpect(status().isCreated())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }

    /** Creates a book and puts it on this user's shelf; returns the entry id. */
    private long addBookToShelf(MockHttpSession session, String title) throws Exception {
        String book = mockMvc.perform(post("/api/v1/media/books").session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "title": "%s", "authors": ["Someone"] }
                                """.formatted(title)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long bookId = ((Number) JsonPath.read(book, "$.id")).longValue();

        String entry = mockMvc.perform(post("/api/v1/entries").session(session).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"mediaItemId\": %d }".formatted(bookId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(entry, "$.id")).longValue();
    }

    @Test
    void theApiRequiresLogin() throws Exception {
        mockMvc.perform(get("/api/v1/entries"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registeringLogsYouIn() throws Exception {
        String email = uniqueEmail();
        MockHttpSession session = register(email);

        mockMvc.perform(get("/api/v1/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.displayName").value("Reader"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void emailsAreCaseInsensitiveAndUnique() throws Exception {
        String email = uniqueEmail();
        register(email);

        mockMvc.perform(post("/api/v1/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email": "%s", "password": "%s", "displayName": "Copycat" }
                                """.formatted(email.toUpperCase(), PASSWORD)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("An account with that email already exists"));
    }

    @Test
    void loginWithTheRightPasswordWorks() throws Exception {
        String email = uniqueEmail();
        register(email);

        mockMvc.perform(post("/api/v1/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email": "%s", "password": "%s" }
                                """.formatted(email, PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    void wrongPasswordAndUnknownEmailGetTheSameAnswer() throws Exception {
        String email = uniqueEmail();
        register(email);

        mockMvc.perform(post("/api/v1/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email": "%s", "password": "wrong password" }
                                """.formatted(email)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));

        mockMvc.perform(post("/api/v1/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email": "%s", "password": "%s" }
                                """.formatted(uniqueEmail(), PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password"));
    }

    @Test
    void aShortPasswordIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/auth/register").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "email": "%s", "password": "short", "displayName": "Reader" }
                                """.formatted(uniqueEmail())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loggingOutEndsTheSession() throws Exception {
        MockHttpSession session = register(uniqueEmail());

        mockMvc.perform(post("/api/v1/auth/logout").session(session).with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/auth/me").session(session))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void usersCannotSeeOrChangeEachOthersEntries() throws Exception {
        MockHttpSession alice = register(uniqueEmail());
        MockHttpSession bob = register(uniqueEmail());
        long alicesEntry = addBookToShelf(alice, "Alice's Book");

        // Bob's shelf doesn't include it
        mockMvc.perform(get("/api/v1/entries").session(bob))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        // Bob can't read, change or delete it — it simply doesn't exist for him
        mockMvc.perform(get("/api/v1/entries/" + alicesEntry).session(bob))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/v1/entries/" + alicesEntry + "/drop").session(bob).with(csrf()))
                .andExpect(status().isNotFound());
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .delete("/api/v1/entries/" + alicesEntry).session(bob).with(csrf()))
                .andExpect(status().isNotFound());

        // ...and it's still on Alice's shelf, untouched
        mockMvc.perform(get("/api/v1/entries/" + alicesEntry).session(alice))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PLANNED"));
    }
}
