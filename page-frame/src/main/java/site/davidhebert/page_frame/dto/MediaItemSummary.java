package site.davidhebert.page_frame.dto;
import java.util.List;
import site.davidhebert.page_frame.model.MediaItem;

public record MediaItemSummary(Long id, String title, String type, Integer releaseYear, List<String> creators) {
    public static MediaItemSummary from(MediaItem item) {
        return new MediaItemSummary(item.getId(), item.getTitle(), item.getType(),
                item.getReleaseYear(), List.copyOf(item.getCreators()));
    }
}