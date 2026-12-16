package site.davidhebert.page_frame.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record FinishEntryRequest(
        @NotNull LocalDate dateFinished,
        @Min(0) @Max(10) Integer rating) {}