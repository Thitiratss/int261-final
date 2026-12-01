package sit.int204.authlab.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

// ===== B3 (part 1) =====  without this, every @PreAuthorize is silently ignored
@Configuration
@EnableMethodSecurity
public class MethodSecurityConfig {
}
