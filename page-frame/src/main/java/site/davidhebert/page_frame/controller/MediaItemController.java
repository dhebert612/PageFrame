package site.davidhebert.page_frame.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import site.davidhebert.page_frame.dto.BookResponse;
import site.davidhebert.page_frame.dto.CreateBookRequest;
import site.davidhebert.page_frame.dto.CreateMovieRequest;
import site.davidhebert.page_frame.dto.MediaItemSummary;
import site.davidhebert.page_frame.dto.MovieResponse;
import site.davidhebert.page_frame.service.MediaItemService;

@RestController
@RequestMapping("/api/v1/media")
public class MediaItemController {

    private final MediaItemService mediaItemService;

    public MediaItemController(MediaItemService mediaItemService) {
        this.mediaItemService = mediaItemService;
    }

    @GetMapping
    public List<MediaItemSummary> getAllMediaItems() {
        return mediaItemService.getAllMediaItems();
    }

    @GetMapping("/{id}")
    public MediaItemSummary getMediaItem(@PathVariable Long id) {
        return mediaItemService.getMediaItem(id);
    }

    @PostMapping("/books")
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody CreateBookRequest request) {
        BookResponse created = mediaItemService.createBook(
                request.title(),
                request.releaseYear(),
                request.genres(),
                request.authors(),
                request.isbn(),
                request.pageCount(),
                request.workId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/movies")
    public ResponseEntity<MovieResponse> createMovie(@Valid @RequestBody CreateMovieRequest request) {
        MovieResponse created = mediaItemService.createMovie(
                request.title(),
                request.releaseYear(),
                request.genres(),
                request.directors(),
                request.runtimeMinutes(),
                request.imdbId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}