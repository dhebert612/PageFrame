package site.davidhebert.page_frame.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class MovieTest {

    private static final List<String> DIRECTORS = List.of("Denis Villeneuve");

    @Test
    void keepsAllItsFields() {
        Movie movie = new Movie("Dune", 2021, List.of("Science Fiction"), DIRECTORS, 155, "tt1160419");

        assertThat(movie.getTitle()).isEqualTo("Dune");
        assertThat(movie.getReleaseYear()).isEqualTo(2021);
        assertThat(movie.getDirectors()).containsExactly("Denis Villeneuve");
        assertThat(movie.getRuntimeMinutes()).isEqualTo(155);
        assertThat(movie.getImdbId()).isEqualTo("tt1160419");
        assertThat(movie.getType()).isEqualTo("MOVIE");
    }

    @ParameterizedTest(name = "directors {0} are rejected")
    @NullAndEmptySource
    void requiresAtLeastOneDirector(List<String> directors) {
        assertThatThrownBy(() -> new Movie("Dune", 2021, null, directors, null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void runtimeIsOptional() {
        Movie movie = new Movie("Dune", 2021, null, DIRECTORS, null, null);

        assertThat(movie.getRuntimeMinutes()).isNull();
    }

    @ParameterizedTest(name = "runtime {0} is rejected")
    @ValueSource(ints = {0, -90})
    void rejectsNonPositiveRuntime(int runtime) {
        assertThatThrownBy(() -> new Movie("Dune", 2021, null, DIRECTORS, runtime, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
