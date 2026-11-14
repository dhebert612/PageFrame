package site.davidhebert.page_frame.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import site.davidhebert.page_frame.model.MediaItem;

public interface MediaItemRepository extends JpaRepository<MediaItem, Long>{
    
}
