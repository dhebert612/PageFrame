package site.davidhebert.page_frame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Movie extends MediaItem{

    private List<String> directors;
    private Integer runtimeMinutes;
    private String imdbId;


    public Movie(String title, Integer releaseYear, List<String> genres, List<String> directors, Integer runtimeMinutes, String imdbId){
        super(title, releaseYear, genres);
        if(directors == null || directors.isEmpty()) throw new IllegalArgumentException("must have at least 1 director");
        if(runtimeMinutes != null && runtimeMinutes <= 0) throw new IllegalArgumentException("runtime must be above 0");
        this.directors = new ArrayList<>(directors);
        this.runtimeMinutes = runtimeMinutes;
        this.imdbId = imdbId;
    }


    public List<String> getDirectors() {
        return Collections.unmodifiableList(this.directors);
    }


    public Integer getRuntimeMinutes() {
        return runtimeMinutes;
    }


    public String getImdbId() {
        return imdbId;
    }

    

}