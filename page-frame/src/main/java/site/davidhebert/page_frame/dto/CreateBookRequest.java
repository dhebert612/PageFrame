package site.davidhebert.page_frame.dto;

import java.util.List;

public record CreateBookRequest(
        String title,
        Integer releaseYear,
        List<String> genres,
        List<String> authors,
        String isbn,
        Integer pageCount,
        String workId) {
}