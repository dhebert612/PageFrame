package site.davidhebert.page_frame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.OrderColumn;

@Entity
public class Movie extends MediaItem {

    @ElementCollection
    @OrderColumn
    private List<String> directors = new ArrayList<>();

    private Integer runtimeMinutes;

    private String imdbId;

    public Movie(String title, Integer releaseYear, List<String> genres,
                 List<String> directors, Integer runtimeMinutes, String imdbId) {
        super(title, releaseYear, genres);

        if (directors == null || directors.isEmpty()) {
            throw new IllegalArgumentException("must have at least 1 director");
        }

        // TODO (practice): runtimeMinutes is optional, but if it's provided it must be positive.
        if(runtimeMinutes != null && runtimeMinutes <= 0) throw new IllegalArgumentException("runtime minutes must be positive");

        // TODO (practice): copy the directors into this.directors (same pattern as Book).
        this.directors.addAll(directors);

        this.runtimeMinutes = runtimeMinutes;
        this.imdbId = imdbId;
    }

    // Required by JPA
    protected Movie() {
    }

    public List<String> getDirectors() {
        return Collections.unmodifiableList(directors);
    }

    public Integer getRuntimeMinutes() {
        return runtimeMinutes;
    }

    public String getImdbId() {
        return imdbId;
    }

    @Override
    public String getType() {
        return "MOVIE";
    }
}