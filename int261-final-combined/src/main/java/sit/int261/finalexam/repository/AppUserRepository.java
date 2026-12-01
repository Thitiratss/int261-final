package sit.int261.finalexam.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sit.int261.finalexam.entity.AppUser;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);
    boolean existsByUsername(String username);
}
