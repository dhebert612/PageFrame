package site.davidhebert.page_frame.dto;

import java.time.LocalDate;
import site.davidhebert.page_frame.model.Entry;
import site.davidhebert.page_frame.model.Status;

public record EntryResponse(Long id, Status status, Integer rating, String notes, LocalDate dateAdded, LocalDate dateStarted, LocalDate dateFinished, MediaItemSummary mediaItem){
    public static EntryResponse from(Entry entry){
        return new EntryResponse(entry.getId(), entry.getStatus(), entry.getRating(), entry.getNotes(), entry.getDateAdded(), entry.getDateStarted(), entry.getDateFinished(), MediaItemSummary.from(entry.getItem()));
    }
}