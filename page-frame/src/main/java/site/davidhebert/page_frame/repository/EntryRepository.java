package site.davidhebert.page_frame.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import site.davidhebert.page_frame.model.Entry;

public interface EntryRepository extends JpaRepository<Entry, Long> {

    /** One user's shelf, with each entry's media item loaded in the same query (no N+1). */
    @Query("select e from Entry e join fetch e.item where e.ownerId = :ownerId order by e.id")
    List<Entry> findAllWithItemByOwnerId(@Param("ownerId") Long ownerId);

    /** An entry only if it belongs to this user — anyone else's id behaves as if it didn't exist. */
    Optional<Entry> findByIdAndOwnerId(Long id, Long ownerId);

    /** Is any entry (from any user) still pointing at this media item? */
    boolean existsByItemId(Long itemId);
}
