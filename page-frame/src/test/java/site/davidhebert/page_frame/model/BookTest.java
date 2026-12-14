package site.davidhebert.page_frame.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class BookTest {

    private static final List<String> AUTHORS = List.of("Frank Herbert");

    @Test
    void keepsAllItsFields() {
        Book book = new Book("Dune", 1965, List.of("Science Fiction"), AUTHORS, "9780441013593", 412, "OL893415W");

        assertThat(book.getTitle()).isEqualTo("Dune");
        assertThat(book.getReleaseYear()).isEqualTo(1965);
        assertThat(book.getGenres()).containsExactly("Science Fiction");
        assertThat(book.getAuthors()).containsExactly("Frank Herbert");
        assertThat(book.getIsbn()).isEqualTo("9780441013593");
        assertThat(book.getPageCount()).isEqualTo(412);
        assertThat(book.getWorkId()).isEqualTo("OL893415W");
        assertThat(book.getType()).isEqualTo("BOOK");
    }

    @ParameterizedTest(name = "title [{0}] is rejected")
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsBlankTitles(String title) {
        assertThatThrownBy(() -> new Book(title, 1965, null, AUTHORS, null, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest(name = "authors {0} are rejected")
    @NullAndEmptySource
    void requiresAtLeastOneAuthor(List<String> authors) {
        assertThatThrownBy(() -> new Book("Dune", 1965, null, authors, null, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void optionalFieldsCanBeMissing() {
        Book book = new Book("Beowulf", null, null, List.of("Unknown"), null, null, null);

        assertThat(book.getReleaseYear()).isNull();
        assertThat(book.getPageCount()).isNull();
        assertThat(book.getGenres()).isEmpty();
    }

    @ParameterizedTest(name = "page count {0} is rejected")
    @ValueSource(ints = {0, -5})
    void rejectsNonPositivePageCount(int pageCount) {
        assertThatThrownBy(() -> new Book("Dune", 1965, null, AUTHORS, null, pageCount, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void keepsAuthorOrder() {
        Book book = new Book("Good Omens", 1990, null, List.of("Terry Pratchett", "Neil Gaiman"), null, null, null);

        assertThat(book.getAuthors()).containsExactly("Terry Pratchett", "Neil Gaiman");
    }

    @Test
    void copiesTheAuthorListItIsGiven() {
        List<String> authors = new ArrayList<>(List.of("Frank Herbert"));
        Book book = new Book("Dune", 1965, null, authors, null, null, null);

        authors.add("Someone Else");

        assertThat(book.getAuthors()).containsExactly("Frank Herbert");
    }

    @Test
    void authorsCannotBeModifiedFromOutside() {
        Book book = new Book("Dune", 1965, null, AUTHORS, null, null, null);

        assertThatThrownBy(() -> book.getAuthors().add("Someone Else"))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
