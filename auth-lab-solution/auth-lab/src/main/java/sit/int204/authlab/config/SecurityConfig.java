package sit.int204.authlab.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import sit.int204.authlab.security.JwtAuthenticationEntryPoint;

@Configuration
public class SecurityConfig {

    // ===== B2 =====
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationConverter jwtAuthenticationConverter,
                                                   JwtAuthenticationEntryPoint entryPoint) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/*").hasAuthority("product:read")
                .requestMatchers(HttpMethod.GET, "/api/customers", "/api/customers/*").hasAuthority("customer:read")
                .requestMatchers(HttpMethod.GET, "/api/orders/*").hasAuthority("order:read")
                .requestMatchers(HttpMethod.POST, "/api/orders/*/cancel").hasAuthority("order:cancel")
                .requestMatchers(HttpMethod.PATCH, "/api/customers/*/credit-limit").hasAuthority("customer:credit:update")
                .requestMatchers("/api/admin/**").hasAuthority("user:manage")
                .anyRequest().denyAll())                                  // deny by default
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                .authenticationEntryPoint(entryPoint))
            .exceptionHandling(ex -> ex.authenticationEntryPoint(entryPoint));
        return http.build();
    }
}


// SecurityFilterChain = กำหนดกฎความปลอดภัยของ API

// csrf.disable() = ปิด CSRF

// STATELESS = ไม่ใช้ Session ทุก Request ต้องส่ง Token มา

// DispatcherType.ERROR = อนุญาตให้ Error Dispatch ผ่านได้

// permitAll() = ทุกคนเข้าได้ ไม่ต้อง Authentication

// hasAuthority() = ต้องมีสิทธิ์ตรงกับที่กำหนด

// anyRequest().denyAll() = Request อื่นที่ไม่ได้กำหนดไว้จะถูกปฏิเสธ

// oauth2ResourceServer() = ตั้งค่าให้ Spring Security ทำงานเป็น JWT Resource Server

// jwtAuthenticationConverter = แปลงข้อมูลจาก JWT ให้เป็น Authentication และ Authorities

// authenticationEntryPoint = กำหนดวิธีตอบกลับเมื่อ Authentication ไม่สำเร็จ เช่น HTTP 401

// http.build() = สร้าง SecurityFilterChain

// dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
// อนุญาตให้ Request ประเภท ERROR ผ่านได้ เช่น กรณีเกิด Error ในระบบ

// requestMatchers("/api/auth/**").permitAll()
// API ที่ขึ้นต้นด้วย /api/auth/ ทุกคนเข้าได้ ไม่ต้อง Login

// requestMatchers(HttpMethod.GET, "/api/products", "/api/products/*").hasAuthority("product:read")
// GET ดูข้อมูล Products ต้องมี Authority = product:read

// requestMatchers(HttpMethod.GET, "/api/customers", "/api/customers/*").hasAuthority("customer:read")
// GET ดูข้อมูล Customers ต้องมี Authority = customer:read

// requestMatchers(HttpMethod.GET, "/api/orders/*").hasAuthority("order:read")
// GET ดูข้อมูล Order ต้องมี Authority = order:read

// requestMatchers(HttpMethod.POST, "/api/orders/*/cancel").hasAuthority("order:cancel")
// POST ยกเลิก Order ต้องมี Authority = order:cancel

// requestMatchers(HttpMethod.PATCH, "/api/customers/*/credit-limit").hasAuthority("customer:credit:update")
// PATCH แก้ไข Credit Limit ต้องมี Authority = customer:credit:update

// requestMatchers("/api/admin/**").hasAuthority("user:manage")
// API ที่ขึ้นต้นด้วย /api/admin/ ต้องมี Authority = user:manage

// anyRequest().denyAll()
// Request อื่น ๆ ที่ไม่ได้กำหนดไว้ด้านบน จะถูกปฏิเสธทั้งหมด