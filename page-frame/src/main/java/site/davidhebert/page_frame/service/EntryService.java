package site.davidhebert.page_frame.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public Entry addEntry(Long mediaItemId){
       MediaItem item = mediaItemRepository.findById(mediaItemId).orElseThrow(() -> new IllegalArgumentException("No media item with id " + mediaItemId));
       Entry entry = new Entry(item);
       return entryRepository.save(entry);
    } 

    @Transactional(readOnly = true)
    public Entry getEntry(Long entryId){
        return entryRepository.findById(entryId).orElseThrow(() -> new IllegalArgumentException("No entry with id " + entryId));
    }

    //readOnly = true to skip dirty checking small performance boost
    @Transactional(readOnly = true)
    public List<Entry> getAllEntries(){
        return entryRepository.findAll();
    }

    @Transactional
    public Entry startEntry(Long entryId, LocalDate startDate){
        Entry entry = getEntry(entryId);
        entry.start(startDate);
        return entry;
    }

    @Transactional
    public Entry finishEntry(Long entryId, LocalDate finishDate, Integer rating){
        Entry entry = getEntry(entryId);
        entry.finish(finishDate, rating);
        return entry;
    }

    @Transactional
    public Entry updateNotes(Long entryId, String note){
        Entry entry = getEntry(entryId);
        entry.setNotes(note);
        return entry;
    }

    @Transactional
    public void deleteEntry(Long entryId){
        Entry entry = getEntry(entryId);
        entryRepository.delete(entry);
    }
}
