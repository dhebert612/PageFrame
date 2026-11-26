package site.davidhebert.page_frame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.OrderColumn;

@Entity
public class Book extends MediaItem {

    @ElementCollection
    @OrderColumn
    private List<String> authors = new ArrayList<>();

    private String isbn;

    private Integer pageCount;

    private String workId;

    public Book(String title, Integer releaseYear, List<String> genres,
                List<String> authors, String isbn, Integer pageCount, String workId) {
        super(title, releaseYear, genres);

        if (authors == null || authors.isEmpty()) {
            throw new IllegalArgumentException("must have at least 1 author");
        }

        // TODO (practice): pageCount is optional, but if it's provided it must be positive.
        //   Throw an IllegalArgumentException otherwise. Watch the null case.
        if(pageCount != null && pageCount <= 0) throw new IllegalArgumentException("page count must be positive");

        // TODO (practice): copy the authors into this.authors.
        //   The field is already initialized to an empty list, so don't create a new one.
        this.authors.addAll(authors);

        this.isbn = isbn;
        this.pageCount = pageCount;
        this.workId = workId;
    }

    // Required by JPA: Hibernate creates the object with this, then fills the fields.
    protected Book() {
    }

    public String getType(){
        return "BOOK";
    }

    public List<String> getAuthors() {
        return Collections.unmodifiableList(authors);
    }

    public String getIsbn() {
        return isbn;
    }

    public Integer getPageCount() {
        return pageCount;
    }

    public String getWorkId() {
        return workId;
    }
}