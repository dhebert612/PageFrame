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

@Service
public class EntryService {
    private final EntryRepository entryRepository;
    private final MediaItemRepository mediaItemRepository;

    public EntryService(EntryRepository entryRepository, MediaItemRepository mediaItemRepository){
        this.entryRepository = entryRepository;
        this.mediaItemRepository = mediaItemRepository;
    }

    private Entry loadEntry(Long entryId){
        return entryRepository.findById(entryId).orElseThrow(() -> new NotFoundException("No entry with id " + entryId));
    }

    @Transactional
    public EntryResponse addEntry(Long mediaItemId){
       MediaItem item = mediaItemRepository.findById(mediaItemId).orElseThrow(() -> new NotFoundException("No media item with id " + mediaItemId));
       Entry entry = new Entry(item);
       return EntryResponse.from(entryRepository.save(entry));
    } 

    @Transactional(readOnly = true)
    public EntryResponse getEntry(Long entryId){
        return EntryResponse.from(loadEntry(entryId));
    }

    //readOnly = true to skip dirty checking small performance boost
    @Transactional(readOnly = true)
    public List<EntryResponse> getAllEntries(){
        return entryRepository.findAllWithItem().stream().map(EntryResponse::from).toList();
    }

    @Transactional
    public EntryResponse startEntry(Long entryId, LocalDate startDate){
        Entry entry = loadEntry(entryId);
        entry.start(startDate);
        return EntryResponse.from(entry);
    }

    @Transactional
    public EntryResponse finishEntry(Long entryId, LocalDate finishDate, Integer rating){
        Entry entry = loadEntry(entryId);
        entry.finish(finishDate, rating);
        return EntryResponse.from(entry);
    }

    @Transactional
    public EntryResponse dropEntry(Long entryId) {
        Entry entry = loadEntry(entryId);
        entry.drop();
        return EntryResponse.from(entry);
    }

    @Transactional
    public EntryResponse updateNotes(Long entryId, String note){
        Entry entry = loadEntry(entryId);
        entry.setNotes(note);
        return EntryResponse.from(entry);
    }

    @Transactional
    public void deleteEntry(Long entryId) {
        Entry entry = loadEntry(entryId);
        MediaItem item = entry.getItem();

        entryRepository.delete(entry);

        // The item only exists to be tracked; once nothing tracks it, remove it too
        if (!entryRepository.existsByItemId(item.getId())) {
            mediaItemRepository.delete(item);
        }
    }
}
