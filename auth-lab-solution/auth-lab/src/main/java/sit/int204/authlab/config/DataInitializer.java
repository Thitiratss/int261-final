package sit.int204.authlab.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import sit.int204.authlab.entity.User;
import sit.int204.authlab.repository.UserRepository;

/** Seed users. Every password is "password". */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        add("sales-a",   "sales-a@classic.example",   "SALES_REP");
        add("sales-b",   "sales-b@classic.example",   "SALES_REP");
        add("finance-f", "finance-f@classic.example", "FINANCE");
        add("admin",     "admin@classic.example",     "ADMIN");
    }

    private void add(String username, String email, String roles) {
        if (userRepository.findByUsername(username).isPresent()) return;
        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        u.setRoles(roles);
        u.setPassword(passwordEncoder.encode("password"));
        userRepository.save(u);
    }
}
