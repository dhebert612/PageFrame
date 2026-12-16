package site.davidhebert.page_frame.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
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
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import site.davidhebert.page_frame.dto.EntryResponse;
import site.davidhebert.page_frame.exception.NotFoundException;
import site.davidhebert.page_frame.model.Book;
import site.davidhebert.page_frame.model.Entry;
import site.davidhebert.page_frame.service.EntryService;

/**
 * Web-layer slice test: starts only Spring MVC (controller, JSON, GlobalExceptionHandler),
 * with the service replaced by a mock. Checks URLs, status codes and JSON shape.
 */
@WebMvcTest(EntryController.class)
class EntryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EntryService entryService;

    /** A real response built the same way the service builds it. */
    private static EntryResponse duneResponse(boolean finished) {
        Entry entry = new Entry(new Book("Dune", 1965, null, List.of("Frank Herbert"), null, null, null));
        if (finished) {
            entry.finish(LocalDate.of(2026, 11, 25), 8);
        }
        return EntryResponse.from(entry);
    }

    @Test
    void getEntryReturnsTheEntryAsJson() throws Exception {
        when(entryService.getEntry(1L)).thenReturn(duneResponse(false));

        mockMvc.perform(get("/api/v1/entries/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PLANNED"))
                .andExpect(jsonPath("$.mediaItem.title").value("Dune"))
                .andExpect(jsonPath("$.mediaItem.type").value("BOOK"));
    }

    @Test
    void getUnknownEntryReturns404WithErrorBody() throws Exception {
        when(entryService.getEntry(99L)).thenThrow(new NotFoundException("No entry with id 99"));

        mockMvc.perform(get("/api/v1/entries/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("No entry with id 99"));
    }

    @Test
    void addEntryReturns201() throws Exception {
        when(entryService.addEntry(1L)).thenReturn(duneResponse(false));

        mockMvc.perform(post("/api/v1/entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "mediaItemId": 1 }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PLANNED"));

        verify(entryService).addEntry(1L);
    }

    @Test
    void finishEntryReadsDateAndRatingFromTheBody() throws Exception {
        when(entryService.finishEntry(1L, LocalDate.of(2026, 11, 25), 8)).thenReturn(duneResponse(true));

        mockMvc.perform(post("/api/v1/entries/1/finish")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "dateFinished": "2026-11-25", "rating": 8 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINISHED"))
                .andExpect(jsonPath("$.rating").value(8))
                .andExpect(jsonPath("$.dateFinished").value("2026-11-25"));

        verify(entryService).finishEntry(1L, LocalDate.of(2026, 11, 25), 8);
    }

    @Test
    void invalidFinishReturns400WithTheDomainMessage() throws Exception {
        when(entryService.finishEntry(anyLong(), any(), any()))
        .thenThrow(new IllegalArgumentException("finish date must be after start date"));

        mockMvc.perform(post("/api/v1/entries/1/finish")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "dateFinished": "2026-11-25", "rating": 8 }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.message").value("finish date must be after start date"));
    }

    @Test
    void updateNotesUsesPatch() throws Exception {
        when(entryService.updateNotes(1L, "Loved it")).thenReturn(duneResponse(false));

        mockMvc.perform(patch("/api/v1/entries/1/notes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "notes": "Loved it" }
                                """))
                .andExpect(status().isOk());

        verify(entryService).updateNotes(1L, "Loved it");
    }

    @Test
    void deleteEntryReturns204WithNoBody() throws Exception {
        mockMvc.perform(delete("/api/v1/entries/1"))
                .andExpect(status().isNoContent());

        verify(entryService).deleteEntry(1L);
    }

    @Test
    void deletingAnUnknownEntryReturns404() throws Exception {
        doThrow(new NotFoundException("No entry with id 99"))
                .when(entryService).deleteEntry(anyLong());

        mockMvc.perform(delete("/api/v1/entries/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsANonNumericId() throws Exception {
        mockMvc.perform(get("/api/v1/entries/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value 'abc' for 'id'"));
    }

    @Test
    void rejectsMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/entries").contentType(MediaType.APPLICATION_JSON).content("{ not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Request body is missing or malformed"));
    }

    @Test
    void rejectsARatingOutOfRange() throws Exception {
        mockMvc.perform(post("/api/v1/entries/1/finish").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dateFinished\":\"2026-12-01\",\"rating\":11}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("rating must be less than or equal to 10"));
    }
}
