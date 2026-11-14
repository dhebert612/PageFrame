package site.davidhebert.page_frame.dto;

import java.time.LocalDate;

public record FinishEntryRequest(LocalDate dateFinished, Integer rating){

}