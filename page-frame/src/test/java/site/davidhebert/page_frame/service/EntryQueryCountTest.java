package site.davidhebert.page_frame.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import site.davidhebert.page_frame.IntegrationTest;
import site.davidhebert.page_frame.dto.EntryResponse;
import site.davidhebert.page_frame.model.AppUser;
import site.davidhebert.page_frame.model.Book;
import site.davidhebert.page_frame.model.Entry;
import site.davidhebert.page_frame.model.Movie;
import site.davidhebert.page_frame.repository.AppUserRepository;
import site.davidhebert.page_frame.repository.EntryRepository;
import site.davidhebert.page_frame.repository.MediaItemRepository;

/**
 * Guards against the N+1 query problem on the shelf endpoint.
 *
 * Hibernate's Statistics count every SQL statement it prepares. Loading the shelf
 * must cost a fixed number of queries no matter how many entries there are.
 */
@IntegrationTest
@Transactional
class EntryQueryCountTest {

    private static final int BOOKS = 6;
    private static final int MOVIES = 4;

    @Autowired
    private EntryService entryService;

    @Autowired
    private EntryRepository entryRepository;

    @Autowired
    private MediaItemRepository mediaItemRepository;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @PersistenceContext
    private EntityManager entityManager;

    private Statistics statistics;

    @BeforeEach
    void setUp() {
        statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.setStatisticsEnabled(true);
    }

    @Test
    void loadingTheShelfUsesAFixedNumberOfQueries() {
        Long ownerId = userRepository.save(new AppUser("counter@example.com", "{noop}unused", "Counter")).getId();
        for (int i = 0; i < BOOKS; i++) {
            Book book = mediaItemRepository.save(new Book("Book " + i, 2000 + i, List.of("Fiction"),
                    List.of("Author " + i, "Co-author " + i), null, null, null));
            entryRepository.save(new Entry(book, ownerId));
        }
        for (int i = 0; i < MOVIES; i++) {
            Movie movie = mediaItemRepository.save(new Movie("Movie " + i, 2010 + i, List.of(),
                    List.of("Director " + i), 120, null));
            entryRepository.save(new Entry(movie, ownerId));
        }
        // Send the inserts, then forget everything so the next read really hits PostgreSQL
        entityManager.flush();
        entityManager.clear();
        statistics.clear();

        List<EntryResponse> shelf = entryService.getAllEntries(ownerId);

        long queries = statistics.getPrepareStatementCount();
        System.out.println("GET /entries for " + shelf.size() + " entries ran " + queries + " SQL statements");

        assertThat(shelf).hasSize(BOOKS + MOVIES);
        assertThat(shelf).allSatisfy(entry -> assertThat(entry.mediaItem().creators()).isNotEmpty());
        // 1 query for entries + their media items, 1 batch for book authors, 1 batch for movie directors.
        // Without the fix this is 1 + N items + N creator lists = 21 for these 10 entries.
        assertThat(queries).isLessThanOrEqualTo(3);
    }
}
