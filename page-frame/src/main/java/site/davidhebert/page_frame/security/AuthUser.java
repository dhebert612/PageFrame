package site.davidhebert.page_frame.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import site.davidhebert.page_frame.model.AppUser;

/**
 * The logged-in user as Spring Security sees it. This object is stored in the HTTP session,
 * and controllers receive it with @AuthenticationPrincipal.
 */
public record AuthUser(Long id, String email, String displayName, String passwordHash) implements UserDetails {

    public static AuthUser from(AppUser user) {
        return new AuthUser(user.getId(), user.getEmail(), user.getDisplayName(), user.getPasswordHash());
    }

    @Override
    public String getUsername() { return email; }

    @Override
    public String getPassword() { return passwordHash; }

    /** No roles yet: every user can do the same things, just on their own data. */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() { return List.of(); }
}
