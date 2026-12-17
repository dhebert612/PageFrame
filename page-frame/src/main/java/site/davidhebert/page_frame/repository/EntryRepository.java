package site.davidhebert.page_frame.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import site.davidhebert.page_frame.model.Entry;

public interface EntryRepository extends JpaRepository<Entry, Long> {
    @Query("select e from Entry e join fetch e.item order by e.id")
    List<Entry> findAllWithItem();
    boolean existsByItemId(Long itemId);
}
