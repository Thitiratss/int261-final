package sit.int204.authlab.security;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import sit.int204.authlab.entity.User;
import sit.int204.authlab.repository.UserRepository;

import java.util.List;

@Service
public class JwtUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public JwtUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // ===== A2 =====
    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameOrEmail(usernameOrEmail)
                .orElseThrow(() -> new UsernameNotFoundException(usernameOrEmail));

        List<SimpleGrantedAuthority> authorities = RbacPolicy.authoritiesFor(user.getRoles())
                .stream().map(SimpleGrantedAuthority::new).toList();

        return new AuthUserDetail(user.getId(), user.getUsername(), user.getPassword(), authorities);
    }
}
