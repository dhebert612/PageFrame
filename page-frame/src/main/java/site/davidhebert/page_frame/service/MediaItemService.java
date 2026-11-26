package site.davidhebert.page_frame.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import site.davidhebert.page_frame.dto.BookResponse;
import site.davidhebert.page_frame.dto.MediaItemSummary;
import site.davidhebert.page_frame.dto.MovieResponse;
import site.davidhebert.page_frame.exception.NotFoundException;
import site.davidhebert.page_frame.model.Book;
import site.davidhebert.page_frame.model.MediaItem;
import site.davidhebert.page_frame.model.Movie;
import site.davidhebert.page_frame.repository.MediaItemRepository;

@Service
public class MediaItemService {

    private final MediaItemRepository mediaItemRepository;

    public MediaItemService(MediaItemRepository mediaItemRepository) {
        this.mediaItemRepository = mediaItemRepository;
    }

    private MediaItem loadMedia(Long mediaItemId){
        MediaItem mediaItem = mediaItemRepository.findById(mediaItemId).orElseThrow(() -> new NotFoundException("No media item with id " + mediaItemId));
        return mediaItem;
    }

    @Transactional
    public BookResponse createBook(String title, Integer releaseYear, List<String> genres, List<String> authors, String isbn, Integer pageCount, String workId) {
        Book book = new Book(title, releaseYear, genres, authors, isbn, pageCount, workId);
        return BookResponse.from(mediaItemRepository.save(book));
    }

    @Transactional
    public MovieResponse createMovie(String title, Integer releaseYear, List<String> genres, List<String> directors, Integer runtimeMinutes, String imdbId) {
        Movie movie = new Movie(title, releaseYear, genres, directors, runtimeMinutes, imdbId);
        return MovieResponse.from(mediaItemRepository.save(movie));
    }

    @Transactional(readOnly = true)
    public MediaItemSummary getMediaItem(Long mediaItemId) {
        MediaItem mediaItem = loadMedia(mediaItemId);
        return MediaItemSummary.from(mediaItem);
    }

    @Transactional(readOnly = true)
    public List<MediaItemSummary> getAllMediaItems() {
        return mediaItemRepository.findAll().stream().map((media) -> MediaItemSummary.from(media)).toList();
    }
}