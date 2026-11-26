package site.davidhebert.page_frame.dto;

import java.time.Instant;

public record ErrorResponse(int statusCode, String error, String message, Instant timestamp){
    
}
