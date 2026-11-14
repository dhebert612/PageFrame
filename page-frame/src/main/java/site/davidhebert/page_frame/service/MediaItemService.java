package site.davidhebert.page_frame.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public Book createBook(String title, Integer releaseYear, List<String> genres, List<String> authors, String isbn, Integer pageCount, String workId) {
        Book book = new Book(title, releaseYear, genres, authors, isbn, pageCount, workId);
        return mediaItemRepository.save(book);
    }

    @Transactional
    public Movie createMovie(String title, Integer releaseYear, List<String> genres, List<String> directors, Integer runtimeMinutes, String imdbId) {
        Movie movie = new Movie(title, releaseYear, genres, directors, runtimeMinutes, imdbId);
        return mediaItemRepository.save(movie);
    }

    @Transactional(readOnly = true)
    public MediaItem getMediaItem(Long mediaItemId) {
        MediaItem mediaItem = mediaItemRepository.findById(mediaItemId).orElseThrow(() -> new IllegalArgumentException("No media item with id " + mediaItemId));
        return mediaItem;
    }

    @Transactional(readOnly = true)
    public List<MediaItem> getAllMediaItems() {
        return mediaItemRepository.findAll();
    }
}