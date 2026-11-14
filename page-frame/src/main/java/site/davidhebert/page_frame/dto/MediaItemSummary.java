package site.davidhebert.page_frame.dto;

import site.davidhebert.page_frame.model.MediaItem;

public record MediaItemSummary(Long id, String title, String type) {

    public static MediaItemSummary from(MediaItem item) {
        return new MediaItemSummary(item.getId(), item.getTitle(), item.getType());
    }
}