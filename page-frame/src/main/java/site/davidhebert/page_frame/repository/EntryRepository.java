package site.davidhebert.page_frame.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import site.davidhebert.page_frame.model.Entry;

public interface EntryRepository extends JpaRepository<Entry, Long> {

}
