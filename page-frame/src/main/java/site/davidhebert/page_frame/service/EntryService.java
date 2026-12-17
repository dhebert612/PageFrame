package site.davidhebert.page_frame.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import site.davidhebert.page_frame.dto.EntryResponse;
import site.davidhebert.page_frame.exception.NotFoundException;
import site.davidhebert.page_frame.model.Entry;
import site.davidhebert.page_frame.model.MediaItem;
import site.davidhebert.page_frame.repository.EntryRepository;
import site.davidhebert.page_frame.repository.MediaItemRepository;

/**
 * Every method takes the id of the logged-in user (ownerId) and only ever touches that user's entries.
 * Someone else's entry is reported as "not found" (404), not "forbidden" (403), so ids can't be probed.
 */
@Service
public class EntryService {
    private final EntryRepository entryRepository;
    private final MediaItemRepository mediaItemRepository;

    public EntryService(EntryRepository entryRepository, MediaItemRepository mediaItemRepository) {
        this.entryRepository = entryRepository;
        this.mediaItemRepository = mediaItemRepository;
    }

    private Entry loadEntry(Long ownerId, Long entryId) {
        return entryRepository.findByIdAndOwnerId(entryId, ownerId)
                .orElseThrow(() -> new NotFoundException("No entry with id " + entryId));
    }

    @Transactional
    public EntryResponse addEntry(Long ownerId, Long mediaItemId) {
        MediaItem item = mediaItemRepository.findById(mediaItemId)
                .orElseThrow(() -> new NotFoundException("No media item with id " + mediaItemId));
        return EntryResponse.from(entryRepository.save(new Entry(item, ownerId)));
    }

    @Transactional(readOnly = true)
    public EntryResponse getEntry(Long ownerId, Long entryId) {
        return EntryResponse.from(loadEntry(ownerId, entryId));
    }

    @Transactional(readOnly = true)
    public List<EntryResponse> getAllEntries(Long ownerId) {
        return entryRepository.findAllWithItemByOwnerId(ownerId).stream().map(EntryResponse::from).toList();
    }

    @Transactional
    public EntryResponse startEntry(Long ownerId, Long entryId, LocalDate startDate) {
        Entry entry = loadEntry(ownerId, entryId);
        entry.start(startDate);
        return EntryResponse.from(entry);
    }

    @Transactional
    public EntryResponse finishEntry(Long ownerId, Long entryId, LocalDate finishDate, Integer rating) {
        Entry entry = loadEntry(ownerId, entryId);
        entry.finish(finishDate, rating);
        return EntryResponse.from(entry);
    }

    @Transactional
    public EntryResponse dropEntry(Long ownerId, Long entryId) {
        Entry entry = loadEntry(ownerId, entryId);
        entry.drop();
        return EntryResponse.from(entry);
    }

    @Transactional
    public EntryResponse updateNotes(Long ownerId, Long entryId, String notes) {
        Entry entry = loadEntry(ownerId, entryId);
        entry.setNotes(notes);
        return EntryResponse.from(entry);
    }

    @Transactional
    public void deleteEntry(Long ownerId, Long entryId) {
        Entry entry = loadEntry(ownerId, entryId);
        MediaItem item = entry.getItem();

        entryRepository.delete(entry);

        // The item only exists to be tracked; once nothing tracks it, remove it too
        if (!entryRepository.existsByItemId(item.getId())) {
            mediaItemRepository.delete(item);
        }
    }
}
