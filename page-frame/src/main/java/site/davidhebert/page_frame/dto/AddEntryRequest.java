package site.davidhebert.page_frame.dto;

import jakarta.validation.constraints.NotNull;

public record AddEntryRequest(@NotNull Long mediaItemId) {
}