package sit.int204.authlab.security;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

/**
 * RS256: sign with the PRIVATE key (only this server has it),
 *        verify with the PUBLIC key (anyone may have it, see /api/auth/jwks).
 */
@Component
public class JwtUtils {

    public static final String ACCESS_TOKEN = "ACCESS_TOKEN";
    public static final String REFRESH_TOKEN = "REFRESH_TOKEN";

    private final String issuer;
    private final String keyId;
    private final RSAKey rsaPrivateJwk;
    private final RSAKey rsaPublicJwk;

    public JwtUtils(@Value("${app.security.jwt.issuer}") String issuer,
                    @Value("${app.security.jwt.key-id}") String keyId) {
        this.issuer = issuer;
        this.keyId = keyId;
        try {
            this.rsaPrivateJwk = new RSAKeyGenerator(2048).keyID(keyId).generate();
            this.rsaPublicJwk = rsaPrivateJwk.toPublicJWK();
        } catch (JOSEException e) {
            throw new IllegalStateException(e);
        }
    }

    public RSAKey getPublicJwk() { return rsaPublicJwk; }
    public String getIssuer() { return issuer; }

    // ===== A3 =====
    public String generateToken(AuthUserDetail user, String type, Duration ttl) {
        try {
            Instant now = Instant.now();
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                    .subject(user.getUsername())                         // sub
                    .issuer(issuer)                                      // iss
                    .issueTime(Date.from(now))                           // iat
                    .expirationTime(Date.from(now.plus(ttl)))            // exp
                    .claim("uid", user.getId())
                    .claim("authorities", user.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority).toList())
                    .claim("type", type)
                    .build();

            SignedJWT jwt = new SignedJWT(
                    new JWSHeader.Builder(JWSAlgorithm.RS256).keyID(keyId).build(), claims);
            jwt.sign(new RSASSASigner(rsaPrivateJwk));
            return jwt.serialize();                                     // header.payload.signature
        } catch (JOSEException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Parse + verify signature. Throws 401 when the token is broken or forged. (given) */
    public JWTClaimsSet verifyAndGetClaims(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!jwt.verify(new RSASSAVerifier(rsaPublicJwk))) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid JWT signature");
            }
            return jwt.getJWTClaimsSet();
        } catch (ParseException | JOSEException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid JWT");
        }
    }
}
