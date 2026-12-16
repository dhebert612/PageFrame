package site.davidhebert.page_frame.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import site.davidhebert.page_frame.service.EntryService;

@RestController
@RequestMapping("/api/v1/entries")
public class EntryController {

    private final EntryService entryService;

    public EntryController(EntryService entryService) {
        this.entryService = entryService;
    }

    @GetMapping
    public List<EntryResponse> getAllEntries() {
        return entryService.getAllEntries();
    }

    @GetMapping("/{id}")
    public EntryResponse getEntry(@PathVariable Long id) {
        return entryService.getEntry(id);
    }

    @PostMapping
    public ResponseEntity<EntryResponse> addEntry(@Valid @RequestBody AddEntryRequest request) {
        EntryResponse created = entryService.addEntry(request.mediaItemId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{id}/start")
    public EntryResponse startEntry(@PathVariable Long id, @Valid @RequestBody StartEntryRequest request) {
        return entryService.startEntry(id, request.dateStarted());
    }

    @PostMapping("/{id}/finish")
    public EntryResponse finishEntry(@Valid @RequestBody FinishEntryRequest request, @PathVariable Long id) {
        LocalDate finishDate = request.dateFinished();
        Integer rating = request.rating();
        return entryService.finishEntry(id, finishDate, rating);
    }

    @PostMapping("/{id}/drop")
    public EntryResponse dropEntry(@PathVariable Long id) { 
        return entryService.dropEntry(id); 
    }
    
    @PatchMapping("/{id}/notes")
    public EntryResponse updateNotes(@PathVariable Long id, @Valid @RequestBody UpdateNotesRequest request) {
        return entryService.updateNotes(id, request.notes());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEntry(@PathVariable Long id){
        entryService.deleteEntry(id);
        return ResponseEntity.noContent().build();
    }
}