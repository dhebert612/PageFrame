package site.davidhebert.page_frame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.Table;
import jakarta.persistence.InheritanceType;


@Entity
@Table
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class MediaItem{

    @Id // Marks this field as the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column
    private Integer releaseYear;

    @ElementCollection
    private List<String> genres = new ArrayList<>();


    public MediaItem(String title, Integer releaseYear, List<String> genres){
        if(title == null || title.isBlank()) throw new IllegalArgumentException("title must not be blank");
        this.title = title;
        this.releaseYear = releaseYear;
        if(genres != null) this.genres = new ArrayList<>(genres);
    }

    public abstract String getType();
    public abstract List<String> getCreators();

    protected MediaItem(){
    }

    public Long getId() {
        return id;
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
        this.genres.clear();
        if (genres != null) {
            this.genres.addAll(genres);
    }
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
