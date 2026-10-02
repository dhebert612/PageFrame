package site.davidhebert.page_frame.model;

import java.time.LocalDate;

public class Entry {
    private MediaItem item;
    private Status status;
    private Integer rating;
    private String notes;
    private LocalDate dateAdded;
    private LocalDate dateStarted;
    private LocalDate dateFinished;

    public Entry(MediaItem item, Status status, Integer rating, String notes, LocalDate dateStarted, LocalDate dateFinished){
        if(item == null) throw new IllegalArgumentException("Need to add media item");
        if(status == null) throw new IllegalArgumentException("Need to have status");
        if(rating != null && rating < 0 && rating > 10) throw new IllegalArgumentException("rating must be between 0 - 10");
        if( rating != null && !status.equals(Status.FINISHED)) throw new IllegalArgumentException("Need to finish media first");
        if(status.equals(Status.FINISHED) && dateFinished == null) throw new IllegalArgumentException("Need to set date finished date");
       if(dateFinished != null && this.dateStarted != null && dateFinished.isBefore(dateStarted)) throw new IllegalArgumentException("finish date must be after start date");
        this.item = item;
        this.status = status;
        this.rating = rating;
        this.notes = notes;
        this.dateAdded = LocalDate.now();
        this.dateStarted = dateStarted;
        this.dateFinished = dateFinished;
    }

    public void start(LocalDate dateStarted){
        if(dateStarted == null) throw new IllegalArgumentException("must enter valid start date");
        if(this.status == Status.FINISHED) this.dateFinished = null;
        this.dateStarted = dateStarted;
        this.status = Status.IN_PROGRESS;
    }

    public void finish(LocalDate dateFinished, Integer rating){
        if(rating != null && rating < 0 && rating > 10) throw new IllegalArgumentException("rating must be between 0 - 10");
        if( rating != null && !status.equals(Status.FINISHED)) throw new IllegalArgumentException("Need to finish media first");
        if(status.equals(Status.FINISHED) && dateFinished == null) throw new IllegalArgumentException("Need to set date finished date");
        if(dateFinished != null && this.dateStarted != null && dateFinished.isBefore(dateStarted)) throw new IllegalArgumentException("finish date must be after start date");
        this.dateFinished = dateFinished;
        this.status = Status.FINISHED;
        this.rating = rating;
    }

    public MediaItem getItem() {
        return item;
    }

    public Status getStatus() {
        return status;
    }

    public Integer getRating() {
        return rating;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDate getDateAdded() {
        return dateAdded;
    }

    public LocalDate getDateStarted() {
        return dateStarted;
    }

    public LocalDate getDateFinished() {
        return dateFinished;
    }

    
}
