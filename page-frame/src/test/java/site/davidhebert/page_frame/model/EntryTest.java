package site.davidhebert.page_frame.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Unit tests for the Entry lifecycle rules.
 * Plain JUnit: no Spring, no database — these run in milliseconds.
 */
class EntryTest {

    private static final LocalDate NOV_20 = LocalDate.of(2026, 11, 20);
    private static final LocalDate NOV_25 = LocalDate.of(2026, 11, 25);

    private static final Long OWNER = 1L;

    private Book dune;
    private Entry entry;

    @BeforeEach
    void setUp() {
        dune = new Book("Dune", 1965, List.of("Science Fiction"), List.of("Frank Herbert"), null, 412, null);
        entry = new Entry(dune, OWNER);
    }

    @Nested
    @DisplayName("creating an entry")
    class Creating {

        @Test
        @DisplayName("starts as PLANNED, added today, with nothing else set")
        void newEntryIsPlanned() {
            LocalDate before = LocalDate.now();
            Entry fresh = new Entry(dune, OWNER);
            LocalDate after = LocalDate.now();

            assertThat(fresh.getItem()).isSameAs(dune);
            assertThat(fresh.getOwnerId()).isEqualTo(OWNER);
            assertThat(fresh.getStatus()).isEqualTo(Status.PLANNED);
            assertThat(fresh.getDateAdded()).isBetween(before, after);
            assertThat(fresh.getRating()).isNull();
            assertThat(fresh.getNotes()).isNull();
            assertThat(fresh.getDateStarted()).isNull();
            assertThat(fresh.getDateFinished()).isNull();
        }

        @Test
        @DisplayName("rejects a missing media item")
        void rejectsNullItem() {
            assertThatThrownBy(() -> new Entry(null, OWNER))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("rejects a missing owner")
        void rejectsNullOwner() {
            assertThatThrownBy(() -> new Entry(dune, null))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("starting")
    class Starting {

        @Test
        @DisplayName("moves to IN_PROGRESS and records the start date")
        void startSetsStatusAndDate() {
            entry.start(NOV_20);

            assertThat(entry.getStatus()).isEqualTo(Status.IN_PROGRESS);
            assertThat(entry.getDateStarted()).isEqualTo(NOV_20);
        }

        @Test
        @DisplayName("rejects a missing start date")
        void rejectsNullDate() {
            assertThatThrownBy(() -> entry.start(null))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThat(entry.getStatus()).isEqualTo(Status.PLANNED);
        }

        @Test
        @DisplayName("restarting a finished entry clears its rating and finish date")
        void restartClearsFinishedState() {
            entry.start(NOV_20);
            entry.finish(NOV_25, 8);

            entry.start(LocalDate.of(2026, 12, 1));

            assertThat(entry.getStatus()).isEqualTo(Status.IN_PROGRESS);
            assertThat(entry.getRating()).isNull();
            assertThat(entry.getDateFinished()).isNull();
            assertThat(entry.getDateStarted()).isEqualTo(LocalDate.of(2026, 12, 1));
        }
    }

    @Nested
    @DisplayName("finishing")
    class Finishing {

        @Test
        @DisplayName("sets FINISHED, the finish date and the rating together")
        void finishSetsEverything() {
            entry.start(NOV_20);

            entry.finish(NOV_25, 8);

            assertThat(entry.getStatus()).isEqualTo(Status.FINISHED);
            assertThat(entry.getDateFinished()).isEqualTo(NOV_25);
            assertThat(entry.getRating()).isEqualTo(8);
        }

        @Test
        @DisplayName("allows finishing without a rating")
        void ratingIsOptional() {
            entry.start(NOV_20);

            entry.finish(NOV_25, null);

            assertThat(entry.getStatus()).isEqualTo(Status.FINISHED);
            assertThat(entry.getRating()).isNull();
        }

        @Test
        @DisplayName("allows going straight from PLANNED to FINISHED")
        void finishWithoutStarting() {
            entry.finish(NOV_25, 7);

            assertThat(entry.getStatus()).isEqualTo(Status.FINISHED);
            assertThat(entry.getDateStarted()).isNull();
        }

        @Test
        @DisplayName("allows starting and finishing on the same day")
        void sameDayFinish() {
            entry.start(NOV_25);

            entry.finish(NOV_25, 9);

            assertThat(entry.getStatus()).isEqualTo(Status.FINISHED);
        }

        @Test
        @DisplayName("rejects a missing finish date")
        void rejectsNullDate() {
            assertThatThrownBy(() -> entry.finish(null, 8))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("rejects a finish date before the start date")
        void rejectsFinishBeforeStart() {
            entry.start(NOV_25);

            assertThatThrownBy(() -> entry.finish(NOV_20, 8))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @ParameterizedTest(name = "rating {0} is rejected")
        @ValueSource(ints = {-1, 11, 100})
        void rejectsOutOfRangeRatings(int rating) {
            assertThatThrownBy(() -> entry.finish(NOV_25, rating))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @ParameterizedTest(name = "rating {0} is accepted")
        @ValueSource(ints = {0, 5, 10})
        void acceptsRatingsWithinRange(int rating) {
            entry.finish(NOV_25, rating);

            assertThat(entry.getRating()).isEqualTo(rating);
        }

        @Test
        @DisplayName("a rejected finish leaves the entry unchanged")
        void failedFinishChangesNothing() {
            entry.start(NOV_20);

            assertThatThrownBy(() -> entry.finish(NOV_25, 11))
                    .isInstanceOf(IllegalArgumentException.class);

            assertThat(entry.getStatus()).isEqualTo(Status.IN_PROGRESS);
            assertThat(entry.getDateFinished()).isNull();
            assertThat(entry.getRating()).isNull();
        }
    }

    @Nested
    @DisplayName("dropping")
    class Dropping {

        @Test
        @DisplayName("moves a planned entry to DROPPED")
        void dropsAPlannedEntry() {
            entry.drop();

            assertThat(entry.getStatus()).isEqualTo(Status.DROPPED);
        }

        @Test
        @DisplayName("keeps the start date when dropping something in progress")
        void keepsTheStartDate() {
            entry.start(NOV_20);

            entry.drop();

            assertThat(entry.getStatus()).isEqualTo(Status.DROPPED);
            assertThat(entry.getDateStarted()).isEqualTo(NOV_20);
        }

        @Test
        @DisplayName("rejects dropping a finished entry")
        void rejectsDroppingFinished() {
            entry.finish(NOV_25, 8);

            assertThatThrownBy(entry::drop).isInstanceOf(IllegalArgumentException.class);
            assertThat(entry.getStatus()).isEqualTo(Status.FINISHED);
        }

        @Test
        @DisplayName("rejects dropping twice")
        void rejectsDroppingTwice() {
            entry.drop();

            assertThatThrownBy(entry::drop).isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("can be started again after dropping")
        void canStartAgain() {
            entry.drop();

            entry.start(NOV_25);

            assertThat(entry.getStatus()).isEqualTo(Status.IN_PROGRESS);
        }
    }
}
