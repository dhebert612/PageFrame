package site.davidhebert.page_frame.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import site.davidhebert.page_frame.model.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);
    boolean existsByEmail(String email);
}
