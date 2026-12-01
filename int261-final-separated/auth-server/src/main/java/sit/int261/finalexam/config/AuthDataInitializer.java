package sit.int261.finalexam.config;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import sit.int261.finalexam.entity.AppUser;
import sit.int261.finalexam.repository.AppUserRepository;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AuthDataInitializer implements CommandLineRunner {
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.saveAll(List.of(
                AppUser.builder().username("admin").password(passwordEncoder.encode("12345678")).roles("ROLE_ADMIN,product:read,product:write").build(),
                AppUser.builder().username("sales").password(passwordEncoder.encode("12345678")).roles("ROLE_SALES_REP,product:read").build(),
                AppUser.builder().username("guest").password(passwordEncoder.encode("12345678")).roles("ROLE_GUEST").build()
            ));
        }
    }
}
