package sit.int204.authlab.service;

import com.nimbusds.jwt.JWTClaimsSet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import sit.int204.authlab.dto.LoginRequest;
import sit.int204.authlab.security.AuthUserDetail;
import sit.int204.authlab.security.JwtUserDetailsService;
import sit.int204.authlab.security.JwtUtils;

import java.time.Duration;
import java.util.Date;
import java.util.Map;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUserDetailsService userDetailsService;
    private final JwtUtils jwtUtils;
    private final Duration accessTtl;
    private final Duration refreshTtl;

    public AuthService(AuthenticationManager authenticationManager,
                       JwtUserDetailsService userDetailsService,
                       JwtUtils jwtUtils,
                       @Value("${app.security.jwt.access-token-ttl}") Duration accessTtl,
                       @Value("${app.security.jwt.refresh-token-ttl}") Duration refreshTtl) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtUtils = jwtUtils;
        this.accessTtl = accessTtl;
        this.refreshTtl = refreshTtl;
    }

    // ===== A4 =====
    public Map<String, String> login(LoginRequest req) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(req.username(), req.password()));
        } catch (AuthenticationException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
        // reaching here = username/password OK
        AuthUserDetail user = (AuthUserDetail) authentication.getPrincipal();
        return Map.of(
                "accessToken", jwtUtils.generateToken(user, JwtUtils.ACCESS_TOKEN, accessTtl),
                "refreshToken", jwtUtils.generateToken(user, JwtUtils.REFRESH_TOKEN, refreshTtl));
    }

    // ===== A5 =====
    public Map<String, String> refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token is required");
        }
        JWTClaimsSet claims = jwtUtils.verifyAndGetClaims(refreshToken);     // 401 if signature is bad

        if (!JwtUtils.REFRESH_TOKEN.equals(claims.getClaim("type"))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not a refresh token");
        }
        Date exp = claims.getExpirationTime();
        if (exp == null || exp.before(new Date())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token expired");
        }
        // load the user again -> roles changed since login are picked up
        AuthUserDetail user = (AuthUserDetail) userDetailsService.loadUserByUsername(claims.getSubject());
        return Map.of("accessToken", jwtUtils.generateToken(user, JwtUtils.ACCESS_TOKEN, accessTtl));
    }
}
