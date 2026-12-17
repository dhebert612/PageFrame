package site.davidhebert.page_frame.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import site.davidhebert.page_frame.repository.AppUserRepository;

/** Tells Spring Security how to find a user by the "username" typed at login — here, the email. */
@Service
public class AppUserDetailsService implements UserDetailsService {

    private final AppUserRepository userRepository;

    public AppUserDetailsService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        return userRepository.findByEmail(Emails.normalize(email))
                .map(AuthUser::from)
                .orElseThrow(() -> new UsernameNotFoundException("No user with that email"));
    }
}
