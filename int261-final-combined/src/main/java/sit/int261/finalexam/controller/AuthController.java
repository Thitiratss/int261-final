package sit.int261.finalexam.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import sit.int261.finalexam.entity.AppUser;
import sit.int261.finalexam.repository.AppUserRepository;
import sit.int261.finalexam.security.JwtTokenService;
import sit.int261.finalexam.security.JwtUserDetailsService;
import sit.int261.finalexam.security.RsaKeyManager;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final JwtUserDetailsService userDetailsService;
    private final RsaKeyManager rsaKeyManager;

    @Data
    public static class AuthRequest {
        @NotBlank
        private String username;
        @NotBlank
        @Size(min = 4)
        private String password;
        private String roles;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody AuthRequest req) {
        if (userRepository.existsByUsername(req.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
        String roles = (req.getRoles() != null && !req.getRoles().isBlank())
                ? req.getRoles() : "ROLE_SALES_REP,product:read";

        AppUser saved = userRepository.save(AppUser.builder()
                .username(req.getUsername())
                .password(passwordEncoder.encode(req.getPassword()))
                .roles(roles)
                .build());

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", saved.getId(),
                "username", saved.getUsername(),
                "roles", saved.getRoles()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest req) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );
        UserDetails user = (UserDetails) auth.getPrincipal();
        String accessToken = jwtTokenService.generateToken(user, 3600, "access");
        String refreshToken = jwtTokenService.generateToken(user, 86400, "refresh");

        return ResponseEntity.ok(Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken,
                "tokenType", "Bearer"
        ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        if (username == null || username.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "username is required");
        }
        UserDetails user = userDetailsService.loadUserByUsername(username);
        String accessToken = jwtTokenService.generateToken(user, 3600, "access");
        return ResponseEntity.ok(Map.of("accessToken", accessToken, "tokenType", "Bearer"));
    }

    @GetMapping("/jwks")
    public Map<String, Object> jwks() {
        return rsaKeyManager.getJwkSet().toJSONObject();
    }
}
