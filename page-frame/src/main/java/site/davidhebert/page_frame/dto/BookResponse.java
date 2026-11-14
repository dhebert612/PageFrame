package site.davidhebert.page_frame.dto;

import java.util.List;

import site.davidhebert.page_frame.model.Book;

public record BookResponse(
        Long id,
        String title,
        Integer releaseYear,
        List<String> genres,
        List<String> authors,
        String isbn,
        Integer pageCount,
        String workId) {

    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getReleaseYear(),
                List.copyOf(book.getGenres()),
                List.copyOf(book.getAuthors()),
                book.getIsbn(),
                book.getPageCount(),
                book.getWorkId());
    }
}