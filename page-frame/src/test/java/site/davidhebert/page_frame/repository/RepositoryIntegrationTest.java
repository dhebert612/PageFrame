package site.davidhebert.page_frame.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import site.davidhebert.page_frame.IntegrationTest;
import site.davidhebert.page_frame.model.AppUser;
import site.davidhebert.page_frame.model.Book;
import site.davidhebert.page_frame.model.Entry;
import site.davidhebert.page_frame.model.MediaItem;
import site.davidhebert.page_frame.model.Movie;
import site.davidhebert.page_frame.model.Status;
import site.davidhebert.page_frame.service.EntryService;

/**
 * Repository tests against real PostgreSQL.
 *
 * Each test is @Transactional, so it is rolled back at the end and tests don't see each other's data.
 * flushAndClear() pushes pending SQL to the database and empties Hibernate's first-level cache,
 * so the following find really reads from PostgreSQL instead of returning the object still in memory.
 */
@IntegrationTest
@Transactional
class RepositoryIntegrationTest {

    @Autowired
    private MediaItemRepository mediaItemRepository;

    @Autowired
    private EntryRepository entryRepository;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private EntryService entryService;

    @PersistenceContext
    private EntityManager entityManager;

    private Long ownerId;

    @BeforeEach
    void createOwner() {
        ownerId = userRepository.save(new AppUser("reader@example.com", "{noop}unused", "Reader")).getId();
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void savesABookAndReadsItBackWithAuthorsInOrder() {
        Book saved = mediaItemRepository.save(new Book("Good Omens", 1990, List.of("Fantasy", "Comedy"),
                List.of("Terry Pratchett", "Neil Gaiman"), "9780060853983", 432, null));
        flushAndClear();

        MediaItem loaded = mediaItemRepository.findById(saved.getId()).orElseThrow();

        assertThat(loaded).isInstanceOf(Book.class);
        Book book = (Book) loaded;
        assertThat(book.getTitle()).isEqualTo("Good Omens");
        assertThat(book.getAuthors()).containsExactly("Terry Pratchett", "Neil Gaiman");
        assertThat(book.getGenres()).containsExactlyInAnyOrder("Fantasy", "Comedy");
        assertThat(book.getPageCount()).isEqualTo(432);
    }

    @Test
    void loadsTheRightSubclassThroughThePolymorphicRepository() {
        Long bookId = mediaItemRepository.save(
                new Book("Dune", 1965, List.of(), List.of("Frank Herbert"), null, null, null)).getId();
        Long movieId = mediaItemRepository.save(
                new Movie("Arrival", 2016, List.of(), List.of("Denis Villeneuve"), 116, null)).getId();
        flushAndClear();

        assertThat(mediaItemRepository.findById(bookId).orElseThrow().getType()).isEqualTo("BOOK");
        assertThat(mediaItemRepository.findById(movieId).orElseThrow().getType()).isEqualTo("MOVIE");
        assertThat(mediaItemRepository.findById(movieId).orElseThrow().getCreators())
                .containsExactly("Denis Villeneuve");
    }

    @Test
    void persistsAnEntryLifecycle() {
        Book book = mediaItemRepository.save(
                new Book("Piranesi", 2020, List.of(), List.of("Susanna Clarke"), null, null, null));
        Entry entry = new Entry(book, ownerId);
        entry.start(LocalDate.of(2026, 11, 20));
        entry.finish(LocalDate.of(2026, 11, 25), 9);
        entry.setNotes("A house of endless halls.");
        Long entryId = entryRepository.save(entry).getId();
        flushAndClear();

        Entry loaded = entryRepository.findById(entryId).orElseThrow();

        assertThat(loaded.getOwnerId()).isEqualTo(ownerId);
        assertThat(loaded.getStatus()).isEqualTo(Status.FINISHED);
        assertThat(loaded.getRating()).isEqualTo(9);
        assertThat(loaded.getDateStarted()).isEqualTo(LocalDate.of(2026, 11, 20));
        assertThat(loaded.getDateFinished()).isEqualTo(LocalDate.of(2026, 11, 25));
        assertThat(loaded.getNotes()).isEqualTo("A house of endless halls.");
        assertThat(loaded.getItem().getTitle()).isEqualTo("Piranesi");
    }

    @Test
    void findsAnEntryOnlyForItsOwner() {
        Long otherUserId = userRepository.save(new AppUser("other@example.com", "{noop}unused", "Other")).getId();
        Book book = mediaItemRepository.save(
                new Book("Kindred", 1979, List.of(), List.of("Octavia E. Butler"), null, null, null));
        Long entryId = entryRepository.save(new Entry(book, ownerId)).getId();
        flushAndClear();

        assertThat(entryRepository.findByIdAndOwnerId(entryId, ownerId)).isPresent();
        assertThat(entryRepository.findByIdAndOwnerId(entryId, otherUserId)).isEmpty();
        assertThat(entryRepository.findAllWithItemByOwnerId(otherUserId)).isEmpty();
    }

    @Test
    void deletingTheLastEntryRemovesTheBookAndItsAuthors() {
        Book book = mediaItemRepository.save(
                new Book("Circe", 2018, List.of("Myth"), List.of("Madeline Miller"), null, null, null));
        Long entryId = entryRepository.save(new Entry(book, ownerId)).getId();
        Long bookId = book.getId();
        flushAndClear();

        entryService.deleteEntry(ownerId, entryId);
        flushAndClear();

        assertThat(entryRepository.findById(entryId)).isEmpty();
        assertThat(mediaItemRepository.findById(bookId)).isEmpty();
        Number authorRows = (Number) entityManager
                .createNativeQuery("select count(*) from book_authors where book_id = :id")
                .setParameter("id", bookId)
                .getSingleResult();
        assertThat(authorRows.longValue()).isZero();
    }
}
