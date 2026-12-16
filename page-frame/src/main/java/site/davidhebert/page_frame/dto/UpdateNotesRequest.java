package site.davidhebert.page_frame.dto;

import jakarta.validation.constraints.Size;

public record UpdateNotesRequest(@Size(max = 2000) String notes) {
}