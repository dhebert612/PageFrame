package site.davidhebert.page_frame.dto;

import java.util.List;

import site.davidhebert.page_frame.model.Movie;

public record MovieResponse(
        Long id,
        String title,
        Integer releaseYear,
        List<String> genres,
        List<String> directors,
        Integer runtimeMinutes,
        String imdbId) {

    public static MovieResponse from(Movie movie) {
        return new MovieResponse(movie.getId(), movie.getTitle(), movie.getReleaseYear(), List.copyOf(movie.getGenres()), List.copyOf(movie.getDirectors()), movie.getRuntimeMinutes(), movie.getImdbId());
    }
}