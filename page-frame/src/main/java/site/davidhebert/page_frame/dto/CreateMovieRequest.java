package site.davidhebert.page_frame.dto;

import java.util.List;

public record CreateMovieRequest(
        String title,
        Integer releaseYear,
        List<String> genres,
        List<String> directors,
        Integer runtimeMinutes,
        String imdbId) {
}