package site.davidhebert.page_frame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class MediaItem{
    private String title;
    private Integer releaseYear;
    private List<String> genres;


    public MediaItem(String title, Integer releaseYear, List<String> genres){
        if(title == null || title.isBlank()) throw new IllegalArgumentException("title must not be blank");
        this.title = title;
        this.releaseYear = releaseYear;
        this.genres = new ArrayList<>(genres);
    }

    public String getTitle() {
        return title;
    }


    public Integer getReleaseYear() {
        return releaseYear;
    }


    public List<String> getGenres() {
        return Collections.unmodifiableList(this.genres);
    }

    public void setGenres(List<String> genres) {
        this.genres = genres;
    }
    

    @Override 
    public boolean equals(Object o){
        if(this == o) return true;
        if(o == null || o.getClass() != this.getClass()) return false;
        MediaItem temp = (MediaItem) o;
        return (this.title.equals(temp.title) && Objects.equals(this.releaseYear, temp.releaseYear));
    }

    @Override
    public int hashCode(){
        return Objects.hash(title, releaseYear);
    }
    
    
}
