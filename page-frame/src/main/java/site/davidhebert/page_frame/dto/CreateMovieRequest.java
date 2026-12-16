package site.davidhebert.page_frame.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

public record CreateMovieRequest(
        @NotBlank String title,
        @Positive Integer releaseYear,
        List<@NotBlank String> genres,
        @NotEmpty List<@NotBlank String> directors,
        @Positive Integer runtimeMinutes,
        String imdbId) {
}