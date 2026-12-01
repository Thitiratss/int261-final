package sit.int261.classicmodelapi.products;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.converter.RsaKeyConverters;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;
import java.security.interfaces.RSAPublicKey;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@Configuration
public class SecurityConfig {

    // 1. กำหนด Authentication และ Authorization
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter
    ) throws Exception {

        return http
                .csrf(csrf -> csrf.disable())

                // ไม่เก็บ Session
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // กำหนดสิทธิ์ API
                .authorizeHttpRequests(auth -> auth

                        // GET products ต้องมี product:read
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/products",
                                "/api/products/*"
                        ).permitAll()
//                        .hasAuthority("product:read")

                        // API อื่นไม่อนุญาต
//                        .anyRequest().denyAll()
                                .anyRequest().permitAll()
                )

                // รับ Bearer Token และตรวจสอบ JWT ถ้า Request ไม่มี Bearer Token
                // และ URL ถูกกำหนดเป็น permitAll() ก็ยังเข้าได้ แต่ถ้าส่ง Token ที่ไม่ถูกต้องติดไปด้วย Spring Security จะพยายามตรวจสอบ Token และตอบ 401
//                .oauth2ResourceServer(oauth2 -> oauth2
//                        .jwt(jwt -> jwt
//                                .jwtAuthenticationConverter(
//                                        jwtAuthenticationConverter
//                                )
//                        )
//                )

                .build();

        /**
         * แปลงข้อมูลสิทธิ์จาก JWT claims (รองรับ authorities, roles, scope และ scp) ให้เป็นรายการ GrantedAuthority
         *
         * @return JwtAuthenticationConverter ที่กำหนด converter ของสิทธิ์แล้ว
         */
    }


    // 2. แปลงข้อมูลสิทธิ์จาก JWT
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {

            List<GrantedAuthority> authorities = new ArrayList<>();

            // แบบที่ 1: authorities = [{role: "product:read"}]
            Object authoritiesClaim = jwt.getClaim("authorities");

            if (authoritiesClaim instanceof Collection<?> entries) {

                for (Object entry : entries) {

                    if (entry instanceof Map<?, ?> map) {

                        Object role = map.get("role");

                        if (role instanceof String value
                                && !value.isBlank()) {

                            authorities.add(
                                    new SimpleGrantedAuthority(value)
                            );
                        }

                    } else if (entry instanceof String value
                            && !value.isBlank()) {

                        authorities.add(
                                new SimpleGrantedAuthority(value)
                        );
                    }
                }
            }

            // แบบที่ 2: roles = ["ADMIN", "USER"]
            Object rolesClaim = jwt.getClaim("roles");

            if (rolesClaim instanceof Collection<?> roles) {

                for (Object role : roles) {

                    if (role instanceof String value
                            && !value.isBlank()) {

                        if (value.startsWith("ROLE_")) {
                            authorities.add(
                                    new SimpleGrantedAuthority(value)
                            );
                        } else {
                            authorities.add(
                                    new SimpleGrantedAuthority(
                                            "ROLE_" + value
                                    )
                            );
                        }
                    }
                }
            }

            // แบบที่ 3: scope = "product:read customers:read"
            String scope = jwt.getClaimAsString("scope");

            if (scope != null && !scope.isBlank()) {

                for (String value : scope.split("\\s+")) {

                    authorities.add(
                            new SimpleGrantedAuthority(value)
                    );
                }
            }

            // แบบที่ 4: scp = ["product:read", "customers:read"]
            Object scpClaim = jwt.getClaim("scp");

            if (scpClaim instanceof Collection<?> scopes) {

                for (Object value : scopes) {

                    if (value instanceof String scopeValue
                            && !scopeValue.isBlank()) {

                        authorities.add(
                                new SimpleGrantedAuthority(scopeValue)
                        );
                    }
                }
            }

            return authorities;
        });

        return converter;

        /**
         * โหลด RSA Public Key จากไฟล์ public.pem เพื่อสร้าง JwtDecoder สำหรับตรวจสอบลายเซ็นของ JWT
         *
         * @param publicKeyResource ไฟล์ public key บน classpath
         * @return JwtDecoder สำหรับถอดรหัสและตรวจสอบ JWT
         */
    }


    // 3. อ่าน Public Key เพื่อใช้ตรวจสอบ JWT
    @Bean
    public JwtDecoder jwtDecoder(
            @Value("classpath:public.pem") Resource publicKeyResource
    ) throws IOException {

        RSAPublicKey publicKey = RsaKeyConverters.x509()
                .convert(publicKeyResource.getInputStream());

        return NimbusJwtDecoder
                .withPublicKey(publicKey)
                .build();
    }
}
