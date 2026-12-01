package sit.int204.authlab.config;

import com.nimbusds.jose.JOSEException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import sit.int204.authlab.security.JwtUtils;

/**
 * Resource-server side (given): how an incoming "Authorization: Bearer <token>" is checked.
 * In the INT261 slides the API service downloads the public key from the auth service's /jwks.
 * Here both live in one app, so we hand the public key to the decoder directly.
 */
@Configuration
public class JwtConfig {

    @Bean
    public JwtDecoder jwtDecoder(JwtUtils jwtUtils) throws JOSEException {
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withPublicKey(jwtUtils.getPublicJwk().toRSAPublicKey())   // RS256 signature check
                .build();

        OAuth2TokenValidator<Jwt> onlyAccessToken = jwt ->
                JwtUtils.ACCESS_TOKEN.equals(jwt.getClaimAsString("type"))
                        ? OAuth2TokenValidatorResult.success()
                        : OAuth2TokenValidatorResult.failure(
                        new OAuth2Error("invalid_token", "Refresh token cannot call the API", null));

        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(jwtUtils.getIssuer()),  // exp, nbf, iss
                onlyAccessToken));
        return decoder;
    }

    /** "authorities" claim -> GrantedAuthority, WITHOUT the default "SCOPE_" prefix. */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authorities = new JwtGrantedAuthoritiesConverter();
        authorities.setAuthoritiesClaimName("authorities");
        authorities.setAuthorityPrefix("");
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(authorities);
        return converter;      // principal name = "sub" claim
    }
}
