package site.davidhebert.page_frame.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import site.davidhebert.page_frame.dto.EntryResponse;
import site.davidhebert.page_frame.exception.NotFoundException;
import site.davidhebert.page_frame.model.Book;
import site.davidhebert.page_frame.model.Entry;
import site.davidhebert.page_frame.security.AuthUser;
import site.davidhebert.page_frame.security.SecurityConfig;
import site.davidhebert.page_frame.service.EntryService;

/**
 * Web-layer slice test: Spring MVC + our real SecurityConfig, with the service mocked.
 * Requests run as a fake logged-in user via user(...), and mutating requests carry a CSRF token via csrf().
 */
@WebMvcTest(EntryController.class)
@Import(SecurityConfig.class)
class EntryControllerTest {

    private static final AuthUser DAVID = new AuthUser(7L, "david@example.com", "David", "unused");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EntryService entryService;

    private static RequestPostProcessor loggedIn() {
        return user(DAVID);
    }

    /** A real response built the same way the service builds it. */
    private static EntryResponse duneResponse(boolean finished) {
        Entry entry = new Entry(new Book("Dune", 1965, null, List.of("Frank Herbert"), null, null, null), DAVID.id());
        if (finished) {
            entry.finish(LocalDate.of(2026, 11, 25), 8);
        }
        return EntryResponse.from(entry);
    }

    // ---------- security ----------

    @Test
    void notLoggedInGets401() throws Exception {
        mockMvc.perform(get("/api/v1/entries"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(entryService);
    }

    @Test
    void aChangeWithoutACsrfTokenIsRejected() throws Exception {
        mockMvc.perform(delete("/api/v1/entries/1").with(loggedIn()))
                .andExpect(status().isForbidden());

        verifyNoInteractions(entryService);
    }

    @Test
    void theLoggedInUsersIdIsPassedToTheService() throws Exception {
        when(entryService.getAllEntries(DAVID.id())).thenReturn(List.of(duneResponse(false)));

        mockMvc.perform(get("/api/v1/entries").with(loggedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].mediaItem.title").value("Dune"));

        verify(entryService).getAllEntries(DAVID.id());
    }

    // ---------- endpoints ----------

    @Test
    void getEntryReturnsTheEntryAsJson() throws Exception {
        when(entryService.getEntry(DAVID.id(), 1L)).thenReturn(duneResponse(false));

        mockMvc.perform(get("/api/v1/entries/1").with(loggedIn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PLANNED"))
                .andExpect(jsonPath("$.mediaItem.title").value("Dune"))
                .andExpect(jsonPath("$.mediaItem.type").value("BOOK"))
                .andExpect(jsonPath("$.mediaItem.creators[0]").value("Frank Herbert"));
    }

    @Test
    void getUnknownEntryReturns404WithErrorBody() throws Exception {
        when(entryService.getEntry(DAVID.id(), 99L)).thenThrow(new NotFoundException("No entry with id 99"));

        mockMvc.perform(get("/api/v1/entries/99").with(loggedIn()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("No entry with id 99"));
    }

    @Test
    void addEntryReturns201() throws Exception {
        when(entryService.addEntry(DAVID.id(), 1L)).thenReturn(duneResponse(false));

        mockMvc.perform(post("/api/v1/entries").with(loggedIn()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "mediaItemId": 1 }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PLANNED"));

        verify(entryService).addEntry(DAVID.id(), 1L);
    }

    @Test
    void finishEntryReadsDateAndRatingFromTheBody() throws Exception {
        when(entryService.finishEntry(DAVID.id(), 1L, LocalDate.of(2026, 11, 25), 8)).thenReturn(duneResponse(true));

        mockMvc.perform(post("/api/v1/entries/1/finish").with(loggedIn()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "dateFinished": "2026-11-25", "rating": 8 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINISHED"))
                .andExpect(jsonPath("$.rating").value(8))
                .andExpect(jsonPath("$.dateFinished").value("2026-11-25"));

        verify(entryService).finishEntry(DAVID.id(), 1L, LocalDate.of(2026, 11, 25), 8);
    }

    @Test
    void invalidFinishReturns400WithTheDomainMessage() throws Exception {
        when(entryService.finishEntry(anyLong(), anyLong(), any(), any()))
                .thenThrow(new IllegalArgumentException("finish date must be after start date"));

        mockMvc.perform(post("/api/v1/entries/1/finish").with(loggedIn()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "dateFinished": "2026-11-25", "rating": 8 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.message").value("finish date must be after start date"));
    }

    @Test
    void rejectsARatingOutOfRange() throws Exception {
        mockMvc.perform(post("/api/v1/entries/1/finish").with(loggedIn()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dateFinished\":\"2026-12-01\",\"rating\":11}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("rating must be less than or equal to 10"));
    }

    @Test
    void rejectsANonNumericId() throws Exception {
        mockMvc.perform(get("/api/v1/entries/abc").with(loggedIn()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value 'abc' for 'id'"));
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/entries").with(loggedIn()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{ not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body is missing or malformed"));
    }

    @Test
    void dropEntryNeedsNoBody() throws Exception {
        when(entryService.dropEntry(DAVID.id(), 1L)).thenReturn(duneResponse(false));

        mockMvc.perform(post("/api/v1/entries/1/drop").with(loggedIn()).with(csrf()))
                .andExpect(status().isOk());

        verify(entryService).dropEntry(DAVID.id(), 1L);
    }

    @Test
    void updateNotesUsesPatch() throws Exception {
        when(entryService.updateNotes(DAVID.id(), 1L, "Loved it")).thenReturn(duneResponse(false));

        mockMvc.perform(patch("/api/v1/entries/1/notes").with(loggedIn()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "notes": "Loved it" }
                                """))
                .andExpect(status().isOk());

        verify(entryService).updateNotes(DAVID.id(), 1L, "Loved it");
    }

    @Test
    void deleteEntryReturns204WithNoBody() throws Exception {
        mockMvc.perform(delete("/api/v1/entries/1").with(loggedIn()).with(csrf()))
                .andExpect(status().isNoContent());

        verify(entryService).deleteEntry(DAVID.id(), 1L);
    }

    @Test
    void deletingAnUnknownEntryReturns404() throws Exception {
        doThrow(new NotFoundException("No entry with id 99"))
                .when(entryService).deleteEntry(anyLong(), anyLong());

        mockMvc.perform(delete("/api/v1/entries/99").with(loggedIn()).with(csrf()))
                .andExpect(status().isNotFound());
    }
}
