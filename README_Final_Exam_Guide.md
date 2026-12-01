# Final Exam Guide --- Spring Boot Resource Server + Data Filtering

คู่มือแก้โปรเจกต์ตอนสอบแบบ **"โจทย์เปลี่ยนตรงไหน ให้แก้ไฟล์ไหน
และเปลี่ยนจากอะไรเป็นอะไร"**

ตัวอย่างนี้อิงโปรเจกต์ `sit.int261.classicmodelapi` และ Entity `Product` ของ
Classic Models

> **สำคัญ:** แนวทางนี้เป็น Template สำหรับปรับตามโจทย์จริง
> ไม่ใช่ให้คัดลอกทุกอย่างโดยไม่อ่าน JWT claims, ชื่อ field, path และสิทธิ์ที่โจทย์กำหนด

------------------------------------------------------------------------

## 0. อ่านโจทย์แล้วแยกก่อนว่าต้องแก้อะไร

  -----------------------------------------------------------------------
  คำที่เจอในโจทย์                        ไฟล์ที่มักต้องแก้
  ----------------------------------- -----------------------------------
  Public Key, RSA256, Bearer Token,   `SecurityConfig.java`, `public.pem`
  JWT                                 

  ใครเข้า API ได้ / ใครมีสิทธิ์อ่านหรือเขียน   `SecurityConfig.java`

  `authorities`, `roles`, `scope`,    ตัวแปลง JWT ใน `SecurityConfig.java`
  `scp`                               

  ค้นหาด้วย keyword                     `ProductQueryDto.java`,
                                      `ProductSpecifications.java`

  กรองราคาต่ำสุด/สูงสุด                   DTO + Specifications

  กรองด้วย productLine/vendor          DTO + Specifications

  Pagination, page, size, sort        `ProductController.java`

  ใช้ `findAll(spec, pageable)`        `ProductRepository.java`,
                                      Service/Controller

  เปลี่ยน endpoint หรือ HTTP method      `ProductController.java`
  -----------------------------------------------------------------------

ลำดับทำข้อสอบที่แนะนำ:

1.  ดู Entity ก่อนว่ามี field อะไรและชนิดข้อมูลเป็นอะไร
2.  ทำ DTO ให้ตรงกับเงื่อนไข filter
3.  ทำ Specification สำหรับแต่ละเงื่อนไข
4.  เชื่อม Specification กับ Repository และ Controller
5.  ตั้งค่า JWT Decoder ด้วย Public Key ที่อาจารย์ให้
6.  อ่านโครงสร้าง claims ของ token แล้วแปลงเป็น Authority
7.  กำหนดสิทธิ์ของแต่ละ endpoint
8.  ทดสอบด้วย Bearer Token ที่โจทย์/Test ให้มา

------------------------------------------------------------------------

# Part A --- SecurityConfig / Resource Server

## 1. เข้าใจก่อนว่าโจทย์นี้ให้เราทำอะไร

กรณีอาจารย์บอกว่า:

-   ไม่ต้องทำ Auth Server
-   Test จะส่ง JWT Token ที่เซ็นด้วย `RS256` มาให้
-   อาจารย์จะให้ Public Key

หมายความว่าโปรเจกต์ของเราเป็น **Resource Server** ทำหน้าที่รับ Token และตรวจสอบ
Token เท่านั้น

Flow:

``` text
Test / Client
    |
    | Authorization: Bearer <JWT>
    v
Spring Security
    |
    v
JwtDecoder ใช้ Public Key ตรวจลายเซ็น RS256
    |
    +-- Token ไม่ถูกต้อง / หมดอายุ -> 401 Unauthorized
    |
    +-- Token ถูกต้อง
            |
            v
    อ่าน claims เช่น authorities / roles / scope
            |
            v
    แปลงเป็น GrantedAuthority
            |
            v
    ตรวจสิทธิ์ตาม requestMatchers
            |
            +-- ไม่มีสิทธิ์ -> 403 Forbidden
            |
            +-- มีสิทธิ์ -> เข้า Controller
```

**จำให้แม่น**

-   Authentication = Token นี้ถูกต้องหรือไม่ / ผู้ใช้เป็นใคร
-   Authorization = ผู้ใช้นี้มีสิทธิ์เรียก API นี้หรือไม่
-   Public Key = ใช้ตรวจลายเซ็น Token ไม่ใช่ใช้สร้าง Token
-   Bearer Token = Token ที่ Client ส่งมาใน Header
-   Resource Server ไม่จำเป็นต้องมี `/login`, `/register` หรือสร้าง JWT เอง

## 2. ไฟล์ที่ต้องเตรียม

``` text
src
└── main
    ├── java
    │   └── sit
    │       └── int261
    │           └── classicmodelapi
    │               └── products
    │                   └── SecurityConfig.java
    └── resources
        └── public.pem
```

ถ้าใช้ `@Value("classpath:public.pem")` ต้องวาง `public.pem` ใน
`src/main/resources`

## 3. Public Key เปลี่ยนตรงไหน

โค้ดอ่าน Public Key:

``` java
@Bean
public JwtDecoder jwtDecoder(
        @Value("classpath:public.pem") Resource publicKeyResource
) throws IOException {

    RSAPublicKey publicKey = RsaKeyConverters.x509()
            .convert(publicKeyResource.getInputStream());

    return NimbusJwtDecoder.withPublicKey(publicKey).build();
}
```

เมื่ออาจารย์ให้ Public Key:

1.  เปิด `src/main/resources/public.pem`
2.  วาง Public Key ที่อาจารย์ให้ลงไป
3.  คงบรรทัด `BEGIN PUBLIC KEY` และ `END PUBLIC KEY` ไว้
4.  อย่าใส่เครื่องหมายคำพูดหรือข้อความอธิบายเพิ่มในไฟล์

รูปแบบไฟล์:

``` text
-----BEGIN PUBLIC KEY-----
วางเนื้อหา Public Key จริงที่อาจารย์ให้ตรงนี้
-----END PUBLIC KEY-----
```

> อย่าใช้ข้อความตัวอย่างแทน Key จริง และอย่าเอา Private Key มาใส่

ถ้าโจทย์ให้ Public Key เป็นไฟล์ชื่ออื่นหรืออยู่คนละตำแหน่ง ให้เปลี่ยน path ใน `@Value`
ให้ตรง เช่น:

``` java
@Value("classpath:keys/public.pem")
```

และวางไฟล์ไว้ที่ `src/main/resources/keys/public.pem`

### ถ้าโจทย์ให้ Public Key เป็น String แทนไฟล์

อย่าเปลี่ยนไปใช้วิธี String เองทันที ถ้าโค้ดที่เตรียมไว้ใช้ `Resource` และไฟล์ PEM
ได้อยู่แล้ว ให้ใช้วิธีเดิมก่อน เว้นแต่โจทย์กำหนดรูปแบบการรับ Key มาโดยเฉพาะ

## 4. SecurityConfig ฉบับพื้นฐาน

โครงสร้างหลักที่ต้องจำมี 3 ส่วน:

1.  `SecurityFilterChain` --- กำหนดกติกา API
2.  `JwtAuthenticationConverter` --- แปลง claims เป็น Authority
3.  `JwtDecoder` --- ตรวจ JWT ด้วย Public Key

ตัวอย่างแบบอ่าน claim `authorities` ซึ่งมีค่าเป็น String เช่น `product:read`:

``` java
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter
    ) throws Exception {

        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/products",
                                "/api/products/**"
                        ).hasAuthority("product:read")
                        .anyRequest().denyAll()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        jwtAuthenticationConverter
                                )
                        )
                )
                .build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            List<GrantedAuthority> authorities = new ArrayList<>();

            Object claim = jwt.getClaim("authorities");

            if (claim instanceof Collection<?> values) {
                for (Object value : values) {
                    if (value instanceof String authority) {
                        authorities.add(
                                new SimpleGrantedAuthority(authority)
                        );
                    }
                }
            }

            return authorities;
        });

        return converter;
    }

    @Bean
    public JwtDecoder jwtDecoder(
            @Value("classpath:public.pem") Resource publicKeyResource
    ) throws IOException {

        RSAPublicKey publicKey = RsaKeyConverters.x509()
                .convert(publicKeyResource.getInputStream());

        return NimbusJwtDecoder.withPublicKey(publicKey).build();
    }
}
```

Imports ที่ใช้ในตัวอย่าง:

``` java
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
```

## 5. ถ้าโจทย์เปลี่ยนชื่อ Claim ต้องแก้ตรงไหน

ดู Payload ของ JWT ก่อน (ถ้า Test ให้ตัวอย่าง Token หรือ Claims มา)
แล้วเลือกโค้ดให้ตรงกับรูปแบบจริง

### กรณี A: `authorities` เป็น Array ของ String

ตัวอย่าง:

``` json
{
  "authorities": ["product:read", "product:write"]
}
```

อ่านด้วย:

``` java
Object claim = jwt.getClaim("authorities");

if (claim instanceof Collection<?> values) {
    for (Object value : values) {
        if (value instanceof String authority) {
            authorities.add(
                    new SimpleGrantedAuthority(authority)
            );
        }
    }
}
```

### กรณี B: `roles` เป็น Array

ตัวอย่าง:

``` json
{
  "roles": ["ADMIN", "USER"]
}
```

อ่านด้วย:

``` java
Object claim = jwt.getClaim("roles");

if (claim instanceof Collection<?> values) {
    for (Object value : values) {
        if (value instanceof String role) {
            if (role.startsWith("ROLE_")) {
                authorities.add(
                        new SimpleGrantedAuthority(role)
                );
            } else {
                authorities.add(
                        new SimpleGrantedAuthority("ROLE_" + role)
                );
            }
        }
    }
}
```

ถ้าใช้ `roles` และเติม `ROLE_` แล้ว ให้ตรวจสิทธิ์ด้วย `hasRole("ADMIN")` หรือ
`hasAuthority("ROLE_ADMIN")`

### กรณี C: `scope` เป็น String คั่นด้วยช่องว่าง

ตัวอย่าง:

``` json
{
  "scope": "product:read product:write"
}
```

อ่านด้วย:

``` java
String scope = jwt.getClaimAsString("scope");

if (scope != null && !scope.isBlank()) {
    for (String value : scope.split("\\s+")) {
        authorities.add(
                new SimpleGrantedAuthority(value)
        );
    }
}
```

### กรณี D: `scp` เป็น Array

ตัวอย่าง:

``` json
{
  "scp": ["product:read", "product:write"]
}
```

อ่านด้วย:

``` java
Object claim = jwt.getClaim("scp");

if (claim instanceof Collection<?> values) {
    for (Object value : values) {
        if (value instanceof String scope) {
            authorities.add(
                    new SimpleGrantedAuthority(scope)
            );
        }
    }
}
```

**ข้อควรระวัง:** อย่าอ่านทุก Claim แบบเดาสุ่มแล้วคิดว่าจะถูกเสมอ ต้องดู Token
ที่โจทย์ใช้จริงว่าเก็บสิทธิ์ไว้ตรงไหน และค่าที่อยู่ใน Claim เป็น String, Array หรือ Object

## 6. ถ้าโจทย์เปลี่ยนสิทธิ์ API ต้องแก้ตรงไหน

แก้ใน `.authorizeHttpRequests(...)`

### ตัวอย่าง: GET อ่านได้ด้วย `product:read`

``` java
.authorizeHttpRequests(auth -> auth
        .requestMatchers(HttpMethod.GET, "/api/products/**")
        .hasAuthority("product:read")
        .anyRequest().denyAll()
)
```

### ตัวอย่าง: GET ใช้ read และ POST ใช้ write

``` java
.authorizeHttpRequests(auth -> auth
        .requestMatchers(HttpMethod.GET, "/api/products/**")
        .hasAuthority("product:read")

        .requestMatchers(HttpMethod.POST, "/api/products")
        .hasAuthority("product:write")

        .anyRequest().denyAll()
)
```

### ตัวอย่าง: GET ใช้ ROLE_USER

``` java
.requestMatchers(HttpMethod.GET, "/api/products/**")
.hasRole("USER")
```

เทียบกัน:

  คำสั่ง                             Authority ที่ต้องมี
  -------------------------------- -----------------
  `hasAuthority("product:read")`   `product:read`
  `hasAuthority("ROLE_ADMIN")`     `ROLE_ADMIN`
  `hasRole("ADMIN")`               `ROLE_ADMIN`

`hasRole("ADMIN")` จะเติม `ROLE_` ให้อัตโนมัติ จึงไม่ควรเขียน
`hasRole("ROLE_ADMIN")`

## 7. ถ้าโจทย์มีหลาย Endpoint

ตัวอย่าง:

``` java
.authorizeHttpRequests(auth -> auth
        .requestMatchers(HttpMethod.GET, "/api/products/**")
        .hasAuthority("product:read")

        .requestMatchers(HttpMethod.POST, "/api/products")
        .hasAuthority("product:create")

        .requestMatchers(HttpMethod.PUT, "/api/products/**")
        .hasAuthority("product:update")

        .requestMatchers(HttpMethod.PATCH, "/api/products/**")
        .hasAuthority("product:update")

        .requestMatchers(HttpMethod.DELETE, "/api/products/**")
        .hasAuthority("product:delete")

        .anyRequest().denyAll()
)
```

ถ้าโจทย์กำหนดสิทธิ์ต่างจากตัวอย่าง ให้เปลี่ยน String ใน `hasAuthority(...)` ให้ตรงกับ
Token และโจทย์

> ระวังลำดับ `requestMatchers`: กฎที่ match ก่อนอาจถูกใช้ก่อน
> ควรเขียนกฎเฉพาะก่อนกฎกว้าง

## 8. HTTP Status ที่ควรจำ

  Status               ความหมาย
  -------------------- -------------------------------
  `200 OK`             เรียกสำเร็จ
  `201 Created`        สร้างข้อมูลสำเร็จ
  `400 Bad Request`    Request หรือ Parameter ไม่ถูกต้อง
  `401 Unauthorized`   ไม่มี Token หรือ Token ไม่ถูกต้อง
  `403 Forbidden`      Token ผ่าน แต่ไม่มีสิทธิ์
  `404 Not Found`      ไม่พบข้อมูล

------------------------------------------------------------------------

# Part B --- Data Filtering ด้วย JPA Specification

## 9. ภาพรวมการทำงาน

``` text
Client ส่ง Query Parameters
        |
        v
ProductController
        |
        v
ProductQueryDto
        |
        v
ProductSpecifications
        |
        v
Specification<Product>
        |
        v
ProductRepository.findAll(spec, pageable)
        |
        v
ผลลัพธ์แบบ Page<Product>
```

ตัวอย่าง URL:

``` text
GET /api/products?keyword=car&minPrice=50&maxPrice=100&minStock=10&page=0&size=5
```

ความหมาย:

-   `keyword=car` ค้นหาชื่อสินค้าหรือผู้ขายที่มีคำว่า car
-   `minPrice=50` ราคาต้องไม่น้อยกว่า 50
-   `maxPrice=100` ราคาต้องไม่เกิน 100
-   `minStock=10` จำนวนสินค้าในคลังต้องไม่น้อยกว่า 10
-   `page=0` หน้าแรก (เริ่มนับจาก 0)
-   `size=5` หน้าละ 5 รายการ

## 10. ตรวจ Entity ก่อนสร้าง Filter

ตัวอย่างนี้อิง Product ที่มี field:

  Field               ชนิดข้อมูลตัวอย่าง   ใช้กรอง
  ------------------- --------------- ------------------
  `productCode`       `String`        รหัสสินค้า
  `productName`       `String`        Keyword
  `productVendor`     `String`        Keyword / Vendor
  `productLine`       `String`        Product Line
  `buyPrice`          `BigDecimal`    Min / Max Price
  `quantityInStock`   `Short`         Min Stock
  `msrp`              `BigDecimal`    ราคาขายปลีก

ถ้าโจทย์ใช้ Entity อื่น ให้เปลี่ยนชื่อ field และชนิดข้อมูลตาม Entity จริง อย่าสร้างชื่อ
field ขึ้นมาเอง

## 11. Repository ต้องเพิ่มอะไร

จากเดิม:

``` java
public interface ProductRepository
        extends JpaRepository<Product, String> {
}
```

เปลี่ยนเป็น:

``` java
public interface ProductRepository
        extends JpaRepository<Product, String>,
                JpaSpecificationExecutor<Product> {
}
```

จุดสำคัญคือเพิ่ม:

``` java
JpaSpecificationExecutor<Product>
```

เพื่อให้เรียกได้ทั้ง:

``` java
findAll(spec);
findAll(spec, pageable);
```

ถ้าไม่เพิ่ม interface นี้ จะเรียก `findAll(spec, pageable)` ไม่ได้

## 12. สร้าง ProductQueryDto

สร้างไฟล์ `ProductQueryDto.java`

``` java
package sit.int261.classicmodelapi.products;

import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter
@Setter
public class ProductQueryDto {

    private String keyword;

    private BigDecimal minPrice;

    private BigDecimal maxPrice;

    private Integer minStock;

    private String productLine;
}
```

### ถ้าโจทย์เพิ่มเงื่อนไขใหม่

ตัวอย่างโจทย์: ให้ค้นหาตาม Vendor ด้วย

เพิ่ม field ใน DTO:

``` java
private String vendor;
```

จำหลักการ:

-   เพิ่มตัวแปรใน DTO ก่อน
-   เพิ่ม Specification สำหรับตัวแปรนั้น
-   เพิ่มการเชื่อมเงื่อนไขใน `createSpecFrom()`

DTO เป็นตัวรับค่าจาก Query Parameters ไม่ใช่ตัวเขียน SQL

## 13. สร้าง ProductSpecifications

สร้างไฟล์ `ProductSpecifications.java`

``` java
package sit.int261.classicmodelapi.products;

import org.springframework.data.jpa.domain.Specification;
import sit.int261.classicmodelapi.Product;

import java.math.BigDecimal;

public class ProductSpecifications {

    // 1. ค้นหาจากชื่อสินค้า หรือชื่อผู้ขาย
    public static Specification<Product> hasNameLike(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return null;
        }

        String value = "%" + keyword.toLowerCase() + "%";

        return (root, query, cb) ->
                cb.or(
                        cb.like(
                                cb.lower(root.get("productName")),
                                value
                        ),
                        cb.like(
                                cb.lower(root.get("productVendor")),
                                value
                        )
                );
    }

    // 2. กรองช่วงราคา
    public static Specification<Product> priceBetween(
            BigDecimal minPrice,
            BigDecimal maxPrice
    ) {

        if (minPrice == null && maxPrice == null) {
            return null;
        }

        if (minPrice != null && maxPrice != null) {
            return (root, query, cb) ->
                    cb.between(
                            root.get("buyPrice"),
                            minPrice,
                            maxPrice
                    );
        }

        if (minPrice != null) {
            return (root, query, cb) ->
                    cb.greaterThanOrEqualTo(
                            root.get("buyPrice"),
                            minPrice
                    );
        }

        return (root, query, cb) ->
                cb.lessThanOrEqualTo(
                        root.get("buyPrice"),
                        maxPrice
                );
    }

    // 3. จำนวนสินค้าในคลังต้องไม่น้อยกว่า
    public static Specification<Product> stockAtLeast(Integer minStock) {

        if (minStock == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(
                        root.get("quantityInStock"),
                        minStock.shortValue()
                );
    }

    // 4. กรองตาม Product Line
    public static Specification<Product> hasProductLine(
            String productLine
    ) {

        if (productLine == null || productLine.isBlank()) {
            return null;
        }

        return (root, query, cb) ->
                cb.equal(
                        cb.lower(root.get("productLine")),
                        productLine.toLowerCase()
                );
    }

    // 5. รวมทุกเงื่อนไข
    public static Specification<Product> createSpecFrom(
            ProductQueryDto filters
    ) {

        Specification<Product> spec =
                (root, query, cb) -> cb.conjunction();

        if (filters.getKeyword() != null) {
            spec = spec.and(
                    hasNameLike(filters.getKeyword())
            );
        }

        if (filters.getMinPrice() != null
                || filters.getMaxPrice() != null) {
            spec = spec.and(
                    priceBetween(
                            filters.getMinPrice(),
                            filters.getMaxPrice()
                    )
            );
        }

        if (filters.getMinStock() != null) {
            spec = spec.and(
                    stockAtLeast(filters.getMinStock())
            );
        }

        if (filters.getProductLine() != null) {
            spec = spec.and(
                    hasProductLine(filters.getProductLine())
            );
        }

        return spec;
    }
}
```

## 14. ถ้าโจทย์เปลี่ยนชื่อ Field ให้แก้ตรงไหน

ตัวอย่าง: เดิมกรอง `buyPrice` แต่โจทย์ให้กรอง `msrp`

เดิม:

``` java
root.get("buyPrice")
```

เปลี่ยนเป็น:

``` java
root.get("msrp")
```

ต้องเปลี่ยนทุกจุดที่ใช้ field ราคานี้ใน Specification ให้ตรงกัน

ตัวอย่าง: เดิมค้นหา `productName` แต่โจทย์ให้ค้นหา `productVendor`

เดิม:

``` java
root.get("productName")
```

เปลี่ยนเป็น:

``` java
root.get("productVendor")
```

ข้อควรจำ: `root.get("...")` ใช้ชื่อ **Java Entity field** ไม่ใช่ชื่อ column
ในฐานข้อมูลเสมอไป

## 15. ถ้าโจทย์เพิ่ม Filter ใหม่ ให้ทำตาม Pattern นี้

ตัวอย่าง: เพิ่ม Filter `productVendor`

**ขั้นที่ 1 --- เพิ่มใน DTO**

``` java
private String vendor;
```

**ขั้นที่ 2 --- เพิ่ม Specification**

``` java
public static Specification<Product> hasVendor(String vendor) {

    if (vendor == null || vendor.isBlank()) {
        return null;
    }

    return (root, query, cb) ->
            cb.like(
                    cb.lower(root.get("productVendor")),
                    "%" + vendor.toLowerCase() + "%"
            );
}
```

**ขั้นที่ 3 --- เพิ่มใน `createSpecFrom()`**

``` java
if (filters.getVendor() != null) {
    spec = spec.and(
            hasVendor(filters.getVendor())
    );
}
```

**ขั้นที่ 4 --- เรียก URL**

``` text
GET /api/products?vendor=classic
```

จำสูตร:

``` text
DTO field
   -> Specification method
       -> createSpecFrom()
           -> Controller รับ DTO
```

## 16. ถ้าโจทย์เปลี่ยน AND เป็น OR

AND = ต้องตรงทุกเงื่อนไข

``` java
spec = spec.and(hasNameLike(keyword));
spec = spec.and(hasProductLine(productLine));
```

SQL แนวคิด:

``` sql
WHERE product_name LIKE ?
  AND product_line = ?
```

OR = ตรงเงื่อนไขใดเงื่อนไขหนึ่งก็ได้

``` java
spec = spec.or(hasNameLike(keyword));
```

หรือใช้ `cb.or(...)` ภายใน Specification:

``` java
return (root, query, cb) ->
        cb.or(
                cb.like(
                        cb.lower(root.get("productName")),
                        value
                ),
                cb.like(
                        cb.lower(root.get("productVendor")),
                        value
                )
        );
```

สังเกตว่าในตัวอย่าง `hasNameLike()` ใช้ OR ระหว่างชื่อสินค้าและผู้ขาย แต่
`createSpecFrom()` ใช้ AND ระหว่างกลุ่ม Filter แต่ละตัว

## 17. Controller ต้องรับ DTO และ Pageable

ตัวอย่าง Method สำหรับ Search / Filter / Pagination:

``` java
@GetMapping({"", "/search", "/filter"})
public Page<Product> getProducts(
        @ModelAttribute ProductQueryDto filters,
        @PageableDefault(size = 5) Pageable pageable
) {
    return productService.findAll(filters, pageable);
}
```

ตัวอย่าง URL:

``` text
/api/products
/api/products?keyword=car
/api/products?minPrice=50&maxPrice=100
/api/products?productLine=Classic Cars
/api/products?keyword=car&minPrice=50&page=0&size=10
/api/products?sort=buyPrice,asc
```

Spring จะนำ Query Parameters มาใส่ใน DTO ผ่าน `@ModelAttribute` และแปลง
`page`, `size`, `sort` เป็น `Pageable`

## 18. Service ต้องเรียก Specification

``` java
public Page<Product> findAll(
        ProductQueryDto filters,
        Pageable pageable
) {

    Specification<Product> spec =
            ProductSpecifications.createSpecFrom(filters);

    return productRepository.findAll(spec, pageable);
}
```

ถ้าโจทย์ต้องการผลลัพธ์แบบ List ไม่แบ่งหน้า:

``` java
public List<Product> findAll(ProductQueryDto filters) {

    Specification<Product> spec =
            ProductSpecifications.createSpecFrom(filters);

    return productRepository.findAll(spec);
}
```

## 19. Pagination / Sorting

ตัวอย่าง:

``` java
@GetMapping
public Page<Product> getProducts(
        @PageableDefault(size = 5, sort = "productName") Pageable pageable
) {
    return productService.findAll(pageable);
}
```

  Query                                  ความหมาย
  -------------------------------------- ---------------------
  `?page=0`                              หน้าแรก
  `?page=1`                              หน้าที่สอง
  `?size=10`                             10 รายการต่อหน้า
  `?sort=buyPrice,asc`                   เรียงราคาจากน้อยไปมาก
  `?sort=buyPrice,desc`                  เรียงราคาจากมากไปน้อย
  `?page=0&size=10&sort=buyPrice,desc`   ใช้พร้อมกัน

ถ้าโจทย์กำหนด Default size ใหม่ ให้แก้:

``` java
@PageableDefault(size = 5)
```

เป็น เช่น:

``` java
@PageableDefault(size = 10)
```

ถ้าต้องกำหนด Sort:

``` java
@PageableDefault(size = 5, sort = "buyPrice", direction = Sort.Direction.DESC)
```

## 20. Validation ที่ควรตรวจ

ตัวอย่างเงื่อนไขที่ควรตรวจใน Controller:

-   `minPrice` ต้องไม่ติดลบ
-   `maxPrice` ต้องไม่ติดลบ
-   `minPrice` ต้องไม่มากกว่า `maxPrice`
-   `minStock` ต้องไม่ติดลบ
-   `page` ต้องไม่น้อยกว่า 0
-   `size` ต้องอยู่ในช่วงที่โจทย์กำหนด
-   `sort` ต้องเป็นชื่อ Entity field ที่อนุญาต

ตัวอย่างตรวจช่วงราคา:

``` java
if (filters.getMinPrice() != null
        && filters.getMaxPrice() != null
        && filters.getMinPrice().compareTo(filters.getMaxPrice()) > 0) {

    throw new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            "minPrice must not be greater than maxPrice"
    );
}
```

ถ้าโจทย์ไม่ได้ขอ validation เพิ่ม ไม่จำเป็นต้องสร้างกติกาเองจนทำให้ Test ที่ถูกต้องไม่ผ่าน

------------------------------------------------------------------------

# Part C --- Endpoint ที่ควรเตรียม

ตัวอย่างรายการ Endpoint สำหรับ Product:

  Method   Endpoint                              หน้าที่
  -------- ------------------------------------- -----------------------
  GET      `/api/products`                       Find All + Pagination
  GET      `/api/products/{id}`                  Find By ID
  GET      `/api/products/search`                Search Keyword
  GET      `/api/products/filter`                Filter หลายเงื่อนไข
  GET      `/api/products/price-range`           Filter ราคา
  GET      `/api/products/product-line/{line}`   Filter Product Line
  GET      `/api/products/count`                 Count
  GET      `/api/products/exists/{id}`           Check Exists
  POST     `/api/products`                       Create
  PUT      `/api/products/{id}`                  Update
  PATCH    `/api/products/{id}`                  Update บาง Field
  DELETE   `/api/products/{id}`                  Delete

ถ้าใช้ `GET /api/products/{id}` ร่วมกับ path เช่น `/count` หรือ `/search`
ให้ตรวจ Mapping ให้ดี เพื่อไม่ให้ path ชนกัน และควรใช้ path คงที่ที่ชัดเจน

------------------------------------------------------------------------

# Part D --- Cheat Sheet: โจทย์บอกแบบนี้ ให้แก้แบบนี้

  ---------------------------------------------------------------------------
  โจทย์บอกว่า...                        ให้ทำอะไร
  ----------------------------------- ---------------------------------------
  ใช้ RSA256                           ใช้
                                      `NimbusJwtDecoder.withPublicKey(...)`
                                      กับ RSA Public Key

  ให้ Public Key มา                    ใส่ Key ใน `public.pem` หรือ path
                                      ตามที่โค้ดกำหนด

  Token อยู่ใน Authorization Header     ใช้ `.oauth2ResourceServer(...jwt...)`

  Token ไม่มี / ไม่ถูกต้อง                 ระบบตอบ 401

  Token ถูก แต่ไม่มีสิทธิ์                   ระบบตอบ 403

  Claim ชื่อ `roles`                    อ่าน `jwt.getClaim("roles")`

  Claim ชื่อ `authorities`              อ่าน `jwt.getClaim("authorities")`

  Claim ชื่อ `scope`                    อ่าน `jwt.getClaimAsString("scope")`

  ต้องการสิทธิ์ `product:read`            `.hasAuthority("product:read")`

  ต้องการ Role ADMIN                   `.hasRole("ADMIN")`

  ไม่เก็บ Session                       `SessionCreationPolicy.STATELESS`

  ค้นหาคำ                              `cb.like()`

  ไม่สนตัวพิมพ์เล็ก/ใหญ่                    `cb.lower()`

  เท่ากับ                               `cb.equal()`

  อยู่ระหว่างสองค่า                       `cb.between()`

  ตั้งแต่ค่าหนึ่งขึ้นไป                       `cb.greaterThanOrEqualTo()`

  ไม่เกินค่าหนึ่ง                          `cb.lessThanOrEqualTo()`

  ทุกเงื่อนไขต้องตรง                      `.and()`

  เงื่อนไขใดเงื่อนไขหนึ่งตรง                `.or()`

  ต้องการ Pagination + Filter          `findAll(spec, pageable)`

  ต้องการ Filter ไม่แบ่งหน้า              `findAll(spec)`

  ต้องการ Pagination อย่างเดียว          `findAll(pageable)`
  ---------------------------------------------------------------------------

## ความหมายของ Specification ที่ออกสอบบ่อย

  Method                                   ความหมาย
  ---------------------------------------- ------------------------
  `cb.like(path, value)`                   ค้นหาข้อความตามรูปแบบ
  `cb.equal(path, value)`                  เท่ากับ
  `cb.between(path, min, max)`             อยู่ในช่วง
  `cb.greaterThanOrEqualTo(path, value)`   มากกว่าหรือเท่ากับ
  `cb.lessThanOrEqualTo(path, value)`      น้อยกว่าหรือเท่ากับ
  `cb.conjunction()`                       เงื่อนไขจริง ใช้เป็นจุดเริ่มต้น
  `spec.and(otherSpec)`                    รวมเงื่อนไขแบบ AND
  `spec.or(otherSpec)`                     รวมเงื่อนไขแบบ OR

------------------------------------------------------------------------

# Part E --- เช็กลิสต์ก่อนส่ง

## Security

-   [ ] มี `SecurityConfig`
-   [ ] ใช้ `SecurityFilterChain`
-   [ ] ปิด CSRF สำหรับ REST API ตามโจทย์
-   [ ] ตั้ง `SessionCreationPolicy.STATELESS`
-   [ ] เปิด `oauth2ResourceServer().jwt()`
-   [ ] มี `JwtDecoder`
-   [ ] ใส่ Public Key ที่ถูกต้องใน `public.pem`
-   [ ] อ่าน Claim จากชื่อและชนิดข้อมูลที่ Token ใช้จริง
-   [ ] แปลง Claim เป็น `GrantedAuthority`
-   [ ] `hasAuthority` / `hasRole` ตรงกับค่าที่แปลงได้
-   [ ] กำหนด `.anyRequest()` ตามโจทย์

## Data Filtering

-   [ ] DTO มี field ครบตามโจทย์
-   [ ] ชนิดข้อมูลตรงกับ Entity
-   [ ] Repository extends `JpaSpecificationExecutor`
-   [ ] Specification ใช้ชื่อ Entity field ถูกต้อง
-   [ ] เงื่อนไข `null` หมายถึงไม่กรองเงื่อนไขนั้น
-   [ ] Keyword ใช้ `like` และ `lower` ตามต้องการ
-   [ ] ช่วงราคาแยกกรณี min, max และมีทั้งคู่
-   [ ] รวมเงื่อนไข AND / OR ตามโจทย์
-   [ ] Controller รับ `@ModelAttribute` และ `Pageable` ตามต้องการ
-   [ ] เรียก `findAll(spec, pageable)` เมื่อโจทย์ต้องการ Pagination
-   [ ] ตรวจ Validation ตามข้อกำหนด

## ทดสอบ JWT

ใน Postman หรือเครื่องมือที่ใช้ทดสอบ:

``` http
GET /api/products
Authorization: Bearer <TOKEN_FROM_TEST>
```

อย่าสร้าง Token เองถ้าโจทย์บอกว่า Test จะส่ง Token มาให้

------------------------------------------------------------------------

# จุดที่พลาดบ่อยในห้องสอบ

1.  **ใส่ Public Key ผิดรูปแบบ** --- ต้องเป็น PEM ที่มี Header/Footer ถูกต้อง
    และต้องเป็น Public Key ที่คู่กับ Private Key ที่ใช้เซ็น Token
2.  **Claim ไม่ตรง** --- โค้ดอ่าน `roles` แต่ Token ส่ง `authorities` ก็จะไม่ได้
    Authority ตามที่ต้องการ
3.  **เติม `ROLE_` ผิด** --- `hasRole("ADMIN")` ต้องตรงกับ Authority
    `ROLE_ADMIN`
4.  **ใช้ `hasAuthority` กับค่าคนละแบบ** --- `product:read` ไม่เท่ากับ
    `SCOPE_product:read`
5.  **ลืม `JpaSpecificationExecutor`** --- ทำให้ Repository เรียก
    `findAll(spec, pageable)` ไม่ได้
6.  **สะกด Entity field ผิด** --- `root.get("buyPrice")` ต้องตรงกับ Java
    field ใน Entity
7.  **ใช้ `between` ทั้งที่โจทย์ให้ min อย่างเดียว** --- ต้องรองรับ min-only และ
    max-only ด้วย
8.  **ลืม AND/OR** --- ค้นหาชื่อหรือผู้ขายใช้ OR ได้ แต่คนละ Filter มักใช้ AND
    ตามโจทย์
9.  **สับสน page เริ่มจาก 0** --- `page=0` คือหน้าแรก
10. **ใช้ path ชนกัน** --- ตรวจ `/{id}` กับ `/count`, `/search`, `/filter`

------------------------------------------------------------------------

## สูตรจำสั้น ๆ ก่อนเข้าห้องสอบ

**Security**

``` text
Public Key -> JwtDecoder -> ตรวจลายเซ็น
JWT Claims -> JwtAuthenticationConverter -> Authorities
Authorities -> requestMatchers -> อนุญาต / ปฏิเสธ
```

**Data Filtering**

``` text
Query Params -> DTO -> Specification -> Repository -> Page
```

**เมื่อโจทย์เปลี่ยน**

``` text
เปลี่ยนชื่อ/ชนิด field -> แก้ DTO และ Specification
เปลี่ยน Claim -> แก้ JwtAuthenticationConverter
เปลี่ยนสิทธิ์ -> แก้ authorizeHttpRequests
เปลี่ยน Public Key -> เปลี่ยนเนื้อหา public.pem
เปลี่ยน page/size/sort -> แก้ Pageable ใน Controller
```

> ใช้คู่มือนี้เป็นแผนที่นำทาง แล้วเทียบกับโจทย์จริงทุกครั้ง โดยเฉพาะชื่อ Entity field, JWT
> Claim, Authority และ URL เพราะสิ่งเหล่านี้ขึ้นอยู่กับ Test ที่อาจารย์กำหนด
