package site.davidhebert.page_frame.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record StartEntryRequest(@NotNull LocalDate dateStarted) {
}