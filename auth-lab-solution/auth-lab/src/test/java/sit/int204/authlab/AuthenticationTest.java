package sit.int204.authlab;

import com.jayway.jsonpath.JsonPath;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import sit.int204.authlab.entity.User;
import sit.int204.authlab.repository.UserRepository;
import sit.int204.authlab.security.JwtUserDetailsService;
import sit.int204.authlab.security.JwtUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Part A: Authentication (A1-A5) */
class AuthenticationTest extends ApiTestSupport {

    @Autowired UserRepository userRepository;
    @Autowired JwtUserDetailsService userDetailsService;
    @Autowired JwtUtils jwtUtils;

    // ---------- A1 ----------
    @Test @DisplayName("A1 register: stores Argon2 hash, no password in response, roles forced to GUEST")
    void a1_register() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"newbie\",\"password\":\"secret123\","
                                + "\"email\":\"newbie@x.example\",\"roles\":\"ADMIN\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.roles").value("GUEST"));

        User saved = userRepository.findByUsername("newbie").orElseThrow();
        assertThat(saved.getPassword()).startsWith("$argon2id$").isNotEqualTo("secret123");
        assertThat(saved.getRoles()).isEqualTo("GUEST");
    }

    @Test @DisplayName("A1 register: duplicate username -> 409")
    void a1_register_duplicate() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"sales-a\",\"password\":\"x\",\"email\":\"other@x.example\"}"))
                .andExpect(status().isConflict());
    }

    // ---------- A2 ----------
    @Test @DisplayName("A2 loadUserByUsername: role + permissions as authorities")
    void a2_loadUser() {
        UserDetails u = userDetailsService.loadUserByUsername("sales-a");
        List<String> auths = u.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        assertThat(auths).contains("ROLE_SALES_REP", "order:read", "order:cancel")
                .doesNotContain("customer:credit:update");
    }

    @Test @DisplayName("A2 loadUserByUsername: works with email, unknown -> UsernameNotFoundException")
    void a2_loadUser_emailAndUnknown() {
        assertThat(userDetailsService.loadUserByUsername("finance-f@classic.example").getUsername())
                .isEqualTo("finance-f");
        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("nobody"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    // ---------- A3 ----------
    @Test @DisplayName("A3 access token: RS256, kid, sub/iss/uid/authorities/type, 30 min, valid signature")
    void a3_tokenClaims() throws Exception {
        SignedJWT jwt = SignedJWT.parse(accessToken("sales-a"));
        assertThat(jwt.getHeader().getAlgorithm().getName()).isEqualTo("RS256");
        assertThat(jwt.getHeader().getKeyID()).isEqualTo("k-int204-001");
        assertThat(jwt.verify(new RSASSAVerifier(jwtUtils.getPublicJwk()))).isTrue();

        JWTClaimsSet c = jwt.getJWTClaimsSet();
        assertThat(c.getSubject()).isEqualTo("sales-a");
        assertThat(c.getIssuer()).isEqualTo("https://int204.sit.kmutt.ac.th");
        assertThat(c.getLongClaim("uid")).isPositive();
        assertThat(c.getStringListClaim("authorities")).contains("ROLE_SALES_REP", "order:read");
        assertThat(c.getStringClaim("type")).isEqualTo("ACCESS_TOKEN");
        long seconds = (c.getExpirationTime().getTime() - c.getIssueTime().getTime()) / 1000;
        assertThat(seconds).isEqualTo(30 * 60);
    }

    @Test @DisplayName("A3 refresh token: type REFRESH_TOKEN, 7 days")
    void a3_refreshClaims() throws Exception {
        JWTClaimsSet c = SignedJWT.parse(refreshToken("sales-a")).getJWTClaimsSet();
        assertThat(c.getStringClaim("type")).isEqualTo("REFRESH_TOKEN");
        long days = (c.getExpirationTime().getTime() - c.getIssueTime().getTime()) / 86_400_000L;
        assertThat(days).isEqualTo(7);
    }

    // ---------- A4 ----------
    @Test @DisplayName("A4 login: correct -> 200 with accessToken + refreshToken")
    void a4_login_ok() throws Exception {
        String body = loginJson("finance-f", "password");
        assertThat((String) JsonPath.read(body, "$.accessToken")).contains(".");
        assertThat((String) JsonPath.read(body, "$.refreshToken")).contains(".");
    }

    @Test @DisplayName("A4 login: wrong password or unknown user -> 401")
    void a4_login_bad() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"sales-a\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ghost\",\"password\":\"password\"}"))
                .andExpect(status().isUnauthorized());
    }

    // ---------- A5 ----------
    @Test @DisplayName("A5 refresh: refresh token -> 200 new ACCESS token")
    void a5_refresh_ok() throws Exception {
        String body = mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + refreshToken("sales-a") + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String newAccess = JsonPath.read(body, "$.accessToken");
        assertThat(SignedJWT.parse(newAccess).getJWTClaimsSet().getStringClaim("type"))
                .isEqualTo("ACCESS_TOKEN");
    }

    @Test @DisplayName("A5 refresh: using an ACCESS token or garbage -> 401")
    void a5_refresh_bad() throws Exception {
        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"" + accessToken("sales-a") + "\"}"))
                .andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"refreshToken\":\"not.a.jwt\"}"))
                .andExpect(status().isUnauthorized());
    }
}
