package site.davidhebert.page_frame.exception;

/** The request clashes with existing data, e.g. registering an email that's already taken → 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
