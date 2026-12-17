package site.davidhebert.page_frame.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import site.davidhebert.page_frame.dto.UserResponse;
import site.davidhebert.page_frame.exception.ConflictException;
import site.davidhebert.page_frame.model.AppUser;
import site.davidhebert.page_frame.repository.AppUserRepository;
import site.davidhebert.page_frame.security.AppUserDetailsService;
import site.davidhebert.page_frame.security.AuthUser;
import site.davidhebert.page_frame.security.Emails;

@Service
public class AuthService {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    public AuthService(AppUserRepository userRepository, PasswordEncoder passwordEncoder,
                       AppUserDetailsService userDetailsService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        // Checks an email + password: loads the user, then compares the password against the stored hash.
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        this.authenticationManager = new ProviderManager(provider);
    }

    /** Creates the account and logs the new user straight in. */
    public UserResponse register(String email, String password, String displayName,
                                 HttpServletRequest request, HttpServletResponse response) {
        String normalized = Emails.normalize(email);
        if (userRepository.existsByEmail(normalized)) {
            throw new ConflictException("An account with that email already exists");
        }
        userRepository.save(new AppUser(normalized, passwordEncoder.encode(password), displayName.trim()));
        return login(normalized, password, request, response);
    }

    /**
     * Verifies the credentials and stores the logged-in user in the HTTP session.
     * Wrong email or wrong password both throw BadCredentialsException with the same message,
     * so the response doesn't reveal which emails have accounts.
     */
    public UserResponse login(String email, String password,
                              HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(Emails.normalize(email), password));

        // New session id after login (prevents session fixation)
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);

        return UserResponse.from((AuthUser) authentication.getPrincipal());
    }
}
