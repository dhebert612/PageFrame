package site.davidhebert.page_frame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Book extends MediaItem{

    private List<String> authors;
    private String isbn;
    private Integer pageCount;
    private String workId;



    public Book(String title, Integer releaseYear, List<String> genres, List<String> authors, String isbn, Integer pageCount, String workId) {
        super(title, releaseYear, genres);
        if(authors == null || authors.isEmpty()) throw new IllegalArgumentException("must have at least 1 author");
        if(pageCount != null && pageCount <= 0) throw new IllegalArgumentException("page count must be above 0");
        this.authors = new ArrayList<>(authors);
        this.isbn = isbn;
        this.pageCount = pageCount;
        this.workId = workId;
    }

    public List<String> getAuthors() {
        return Collections.unmodifiableList(this.authors);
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
