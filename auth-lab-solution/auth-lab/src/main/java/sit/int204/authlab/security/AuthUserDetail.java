package sit.int204.authlab.security;

import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

/** Spring Security's User + our database id (goes into the "uid" claim). */
public class AuthUserDetail extends org.springframework.security.core.userdetails.User {
    private final Long id;

    public AuthUserDetail(Long id, String username, String password,
                          Collection<? extends GrantedAuthority> authorities) {
        super(username, password, authorities);
        this.id = id;
    }

    public Long getId() { return id; }
}
