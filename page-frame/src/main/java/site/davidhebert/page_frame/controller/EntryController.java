package site.davidhebert.page_frame.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import site.davidhebert.page_frame.dto.AddEntryRequest;
import site.davidhebert.page_frame.dto.EntryResponse;
import site.davidhebert.page_frame.dto.FinishEntryRequest;
import site.davidhebert.page_frame.dto.StartEntryRequest;
import site.davidhebert.page_frame.dto.UpdateNotesRequest;
import site.davidhebert.page_frame.security.AuthUser;
import site.davidhebert.page_frame.service.EntryService;

/** @AuthenticationPrincipal hands us the logged-in user from the session; every call is scoped to them. */
@RestController
@RequestMapping("/api/v1/entries")
public class EntryController {

    private final EntryService entryService;

    public EntryController(EntryService entryService) {
        this.entryService = entryService;
    }

    @GetMapping
    public List<EntryResponse> getAllEntries(@AuthenticationPrincipal AuthUser user) {
        return entryService.getAllEntries(user.id());
    }

    @GetMapping("/{id}")
    public EntryResponse getEntry(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        return entryService.getEntry(user.id(), id);
    }

    @PostMapping
    public ResponseEntity<EntryResponse> addEntry(@AuthenticationPrincipal AuthUser user,
                                                  @Valid @RequestBody AddEntryRequest request) {
        EntryResponse created = entryService.addEntry(user.id(), request.mediaItemId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{id}/start")
    public EntryResponse startEntry(@AuthenticationPrincipal AuthUser user, @PathVariable Long id,
                                    @Valid @RequestBody StartEntryRequest request) {
        return entryService.startEntry(user.id(), id, request.dateStarted());
    }

    @PostMapping("/{id}/finish")
    public EntryResponse finishEntry(@AuthenticationPrincipal AuthUser user, @PathVariable Long id,
                                     @Valid @RequestBody FinishEntryRequest request) {
        return entryService.finishEntry(user.id(), id, request.dateFinished(), request.rating());
    }

    @PostMapping("/{id}/drop")
    public EntryResponse dropEntry(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        return entryService.dropEntry(user.id(), id);
    }

    @PatchMapping("/{id}/notes")
    public EntryResponse updateNotes(@AuthenticationPrincipal AuthUser user, @PathVariable Long id,
                                     @Valid @RequestBody UpdateNotesRequest request) {
        return entryService.updateNotes(user.id(), id, request.notes());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEntry(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        entryService.deleteEntry(user.id(), id);
        return ResponseEntity.noContent().build();
    }
}
