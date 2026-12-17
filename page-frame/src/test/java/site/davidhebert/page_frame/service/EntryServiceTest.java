package site.davidhebert.page_frame.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import site.davidhebert.page_frame.dto.EntryResponse;
import site.davidhebert.page_frame.exception.NotFoundException;
import site.davidhebert.page_frame.model.Book;
import site.davidhebert.page_frame.model.Entry;
import site.davidhebert.page_frame.model.Status;
import site.davidhebert.page_frame.repository.EntryRepository;
import site.davidhebert.page_frame.repository.MediaItemRepository;

/**
 * Service tests with mocked repositories: no database, no Spring context.
 * Constructor injection is what makes this easy — we just call `new EntryService(...)`.
 */
@ExtendWith(MockitoExtension.class)
class EntryServiceTest {

    @Mock
    private EntryRepository entryRepository;

    @Mock
    private MediaItemRepository mediaItemRepository;

    private EntryService service;
    private Book dune;

    @BeforeEach
    void setUp() {
        service = new EntryService(entryRepository, mediaItemRepository);
        dune = new Book("Dune", 1965, List.of("Science Fiction"), List.of("Frank Herbert"), null, 412, null);
    }

    @Test
    void addEntryCreatesAPlannedEntryForAnExistingItem() {
        when(mediaItemRepository.findById(1L)).thenReturn(Optional.of(dune));
        when(entryRepository.save(any(Entry.class))).thenAnswer(call -> call.getArgument(0));

        EntryResponse response = service.addEntry(1L);

        assertThat(response.status()).isEqualTo(Status.PLANNED);
        assertThat(response.mediaItem().title()).isEqualTo("Dune");
        assertThat(response.mediaItem().type()).isEqualTo("BOOK");

        ArgumentCaptor<Entry> saved = ArgumentCaptor.forClass(Entry.class);
        verify(entryRepository).save(saved.capture());
        assertThat(saved.getValue().getItem()).isSameAs(dune);
    }

    @Test
    void addEntryForAnUnknownItemThrowsNotFoundAndSavesNothing() {
        when(mediaItemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addEntry(99L))
                .isInstanceOf(NotFoundException.class);
        verify(entryRepository, never()).save(any());
    }

    @Test
    void getEntryForAnUnknownIdThrowsNotFound() {
        when(entryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getEntry(99L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void getAllEntriesConvertsEveryEntry() {
        Entry first = new Entry(dune);
        Entry second = new Entry(new Book("Emma", 1815, null, List.of("Jane Austen"), null, null, null));
        when(entryRepository.findAllWithItem()).thenReturn(List.of(first, second));

        List<EntryResponse> responses = service.getAllEntries();

        assertThat(responses)
                .extracting(r -> r.mediaItem().title())
                .containsExactly("Dune", "Emma");
    }

    @Test
    void startEntryMovesTheEntryToInProgress() {
        Entry entry = new Entry(dune);
        when(entryRepository.findById(5L)).thenReturn(Optional.of(entry));

        EntryResponse response = service.startEntry(5L, LocalDate.of(2026, 11, 20));

        assertThat(response.status()).isEqualTo(Status.IN_PROGRESS);
        assertThat(response.dateStarted()).isEqualTo(LocalDate.of(2026, 11, 20));
    }

    @Test
    void finishEntryUpdatesTheEntryWithoutAnExplicitSave() {
        Entry entry = new Entry(dune);
        when(entryRepository.findById(5L)).thenReturn(Optional.of(entry));

        EntryResponse response = service.finishEntry(5L, LocalDate.of(2026, 11, 25), 8);

        assertThat(response.status()).isEqualTo(Status.FINISHED);
        assertThat(response.rating()).isEqualTo(8);
        // Inside a real transaction, Hibernate's dirty checking writes the change —
        // the service never needs to call save() for an entity it loaded.
        verify(entryRepository, never()).save(any());
    }

    @Test
    void finishEntryPassesDomainRuleViolationsThrough() {
        Entry entry = new Entry(dune);
        when(entryRepository.findById(5L)).thenReturn(Optional.of(entry));

        assertThatThrownBy(() -> service.finishEntry(5L, LocalDate.of(2026, 11, 25), 11))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void updateNotesSetsTheNotes() {
        Entry entry = new Entry(dune);
        when(entryRepository.findById(5L)).thenReturn(Optional.of(entry));

        EntryResponse response = service.updateNotes(5L, "The desert politics carry the whole book.");

        assertThat(response.notes()).isEqualTo("The desert politics carry the whole book.");
    }

    @Test
    void deleteEntryDeletesTheLoadedEntry() {
        Entry entry = new Entry(dune);
        when(entryRepository.findById(5L)).thenReturn(Optional.of(entry));

        service.deleteEntry(5L);

        verify(entryRepository).delete(entry);
    }

    @Test
    void deleteEntryForAnUnknownIdThrowsNotFoundAndDeletesNothing() {
        when(entryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteEntry(99L))
                .isInstanceOf(NotFoundException.class);
        verify(entryRepository, never()).delete(any());
    }

    @Test
    void deletingTheLastEntryAlsoDeletesItsMediaItem() {
        Book book = new Book("Dune", 1965, null, List.of("Frank Herbert"), null, null, null);
        Entry entry = new Entry(book);
        when(entryRepository.findById(1L)).thenReturn(Optional.of(entry));
        when(entryRepository.existsByItemId(any())).thenReturn(false);

        service.deleteEntry(1L);

        verify(entryRepository).delete(entry);
        verify(mediaItemRepository).delete(book);
    }

    @Test
    void keepsTheMediaItemWhenAnotherEntryStillUsesIt() {
        Book book = new Book("Dune", 1965, null, List.of("Frank Herbert"), null, null, null);
        Entry entry = new Entry(book);
        when(entryRepository.findById(1L)).thenReturn(Optional.of(entry));
        when(entryRepository.existsByItemId(any())).thenReturn(true);

        service.deleteEntry(1L);

        verify(entryRepository).delete(entry);
        verify(mediaItemRepository, never()).delete(any());
    }
}
