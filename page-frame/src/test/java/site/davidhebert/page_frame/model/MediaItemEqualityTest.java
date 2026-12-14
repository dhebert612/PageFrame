package site.davidhebert.page_frame.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

/** Checks the equals/hashCode contract in MediaItem: same class, same title, same year. */
class MediaItemEqualityTest {

    private static Book book(String title, Integer year) {
        return new Book(title, year, null, List.of("An Author"), null, null, null);
    }

    private static Movie movie(String title, Integer year) {
        return new Movie(title, year, null, List.of("A Director"), null, null);
    }

    @Test
    void sameTitleAndYearAreEqualWithTheSameHashCode() {
        Book a = book("Dune", 1965);
        Book b = book("Dune", 1965);

        assertThat(a).isEqualTo(b);
        assertThat(a.hashCode()).isEqualTo(b.hashCode());
    }

    @Test
    void remakesWithADifferentYearAreDifferent() {
        assertThat(movie("Dune", 1984)).isNotEqualTo(movie("Dune", 2021));
    }

    @Test
    void twoUnknownYearsCompareSafely() {
        assertThat(book("Beowulf", null)).isEqualTo(book("Beowulf", null));
        assertThat(book("Beowulf", null)).isNotEqualTo(book("Beowulf", 1000));
    }

    @Test
    void aBookNeverEqualsAMovie() {
        assertThat(book("Dune", 2021)).isNotEqualTo(movie("Dune", 2021));
    }

    @Test
    void neverEqualsNull() {
        assertThat(book("Dune", 1965).equals(null)).isFalse();
    }

    @Test
    void hashSetTreatsEqualItemsAsOne() {
        Set<MediaItem> items = new HashSet<>();
        items.add(book("Dune", 1965));
        items.add(book("Dune", 1965));
        items.add(movie("Dune", 2021));

        assertThat(items).hasSize(2);
    }
}
