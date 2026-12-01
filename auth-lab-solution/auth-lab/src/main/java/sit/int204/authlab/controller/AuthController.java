package sit.int204.authlab.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sit.int204.authlab.dto.LoginRequest;
import sit.int204.authlab.dto.RefreshRequest;
import sit.int204.authlab.dto.RegisterRequest;
import sit.int204.authlab.dto.UserResponse;
import sit.int204.authlab.security.JwtUtils;
import sit.int204.authlab.service.AuthService;
import sit.int204.authlab.service.UserService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final JwtUtils jwtUtils;

    public AuthController(AuthService authService, UserService userService, JwtUtils jwtUtils) {
        this.authService = authService;
        this.userService = userService;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest req) {
        return ResponseEntity.status(201).body(userService.register(req));
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @PostMapping("/refresh")
    public Map<String, String> refresh(@RequestBody RefreshRequest req) {
        return authService.refresh(req.refreshToken());
    }

    /** Public key set (JWKS). Another service can verify our tokens with it. */
    @GetMapping("/jwks")
    public Map<String, Object> jwks() {
        return Map.of("keys", List.of(jwtUtils.getPublicJwk().toJSONObject()));
    }
}
