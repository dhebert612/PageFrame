package site.davidhebert.page_frame.model;

import java.time.LocalDate;
import jakarta.persistence.*;

@Entity
public class Entry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(nullable = false)
    private MediaItem item;
    /** The user whose shelf this entry is on. Stored as an id: we only ever compare it, never navigate it. */
    @Column(name = "user_id", nullable = false)
    private Long ownerId;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;
    private Integer rating;
    @Column(length = 2000)
    private String notes;
    @Column(nullable = false)
    private LocalDate dateAdded;
    private LocalDate dateStarted;
    private LocalDate dateFinished;

    public Entry(MediaItem item, Long ownerId) {
        if (item == null) throw new IllegalArgumentException("entry needs a media item");
        if (ownerId == null) throw new IllegalArgumentException("entry needs an owner");
        this.item = item;
        this.ownerId = ownerId;
        this.status = Status.PLANNED;
        this.dateAdded = LocalDate.now();
    }
    protected Entry(){}

    public void start(LocalDate dateStarted){
        if(dateStarted == null) throw new IllegalArgumentException("must enter valid start date");
        if(this.rating != null) this.rating = null;
        if(this.status == Status.FINISHED) this.dateFinished = null;
        this.dateStarted = dateStarted;
        this.status = Status.IN_PROGRESS;
    }

    public void finish(LocalDate dateFinished, Integer rating){
        if(rating != null && (rating < 0 || rating > 10)) throw new IllegalArgumentException("rating must be between 0 - 10");
        if(dateFinished == null) throw new IllegalArgumentException("Need to set date finished date");
        if(this.dateStarted != null && dateFinished.isBefore(dateStarted)) throw new IllegalArgumentException("finish date must be after start date");
        this.dateFinished = dateFinished;
        this.status = Status.FINISHED;
        this.rating = rating;
    }

    public void drop() {
        if(this.status == Status.FINISHED) throw new IllegalArgumentException("can't drop a finished entry");
        if(this.status == Status.DROPPED) throw new IllegalArgumentException("entry is already dropped");
        this.status = Status.DROPPED;
    }

    public Long getId() { return id; }
    public MediaItem getItem() { return item; }
    public Long getOwnerId() { return ownerId; }
    public Status getStatus() { return status; }
    public Integer getRating() { return rating; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDate getDateAdded() { return dateAdded; }
    public LocalDate getDateStarted() { return dateStarted; }
    public LocalDate getDateFinished() { return dateFinished; }
}
