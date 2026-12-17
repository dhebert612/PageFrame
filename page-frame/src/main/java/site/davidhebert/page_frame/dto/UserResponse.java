package site.davidhebert.page_frame.dto;

import site.davidhebert.page_frame.security.AuthUser;

/** What the frontend gets to know about the logged-in user — never the password hash. */
public record UserResponse(Long id, String email, String displayName) {
    public static UserResponse from(AuthUser user) {
        return new UserResponse(user.id(), user.email(), user.displayName());
    }
}
