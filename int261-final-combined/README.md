# INT261 Final Exam Boilerplate (Full Edition)

ชุดโปรเจกต์เตรียมสอบพร้อม **Auth (RS256 JWT)**, **Dynamic Filtering (`JpaSpecificationExecutor`) ครบทุกท่า**, **Pagination & Safe Sorting (`PaginationHelper`)**, **Global Exception Handler (`@RestControllerAdvice`)**, **Bean Validation (`@Valid`)** และ **Detail / Child Endpoints**

---

## 1. โครงสร้างโปรเจกต์ในชุดนี้

### A. แบบรวมโปรเจกต์เดียว (`int261-final-combined` — Port `8080`)
* รันตัวเดียวจบทั้ง **Auth Server + Resource Server**
* มี `AppServiceWebSecurityConfig`, `JwtUserDetailsService`, `JwtTokenService`, `RsaKeyManager`, `GlobalExceptionHandler`, `ProductSpecification`, `PaginationHelper` ครบในที่เดียว

### B. แบบแยกโปรเจกต์ (`int261-final-separated`: `auth-server` + `resource-api`)
* **`auth-server` (Port `9091`):** Register, Login, Refresh Token (RS256) และแจก Public Key ที่ `/api/auth/jwks`
* **`resource-api` (Port `8080`):** ตรวจ JWT จาก `9091` พร้อมระบบ Filter, Pagination, Validation, Exception Handler และ CRUD + Detail + Child Endpoints

---

## 2. สรุปฟีเจอร์ที่ดักไว้ให้ครบตามแนวข้อสอบ

### 2.1 Dynamic Filtering (`ProductSpecification.java`)
ดักครบทุกเคสที่ข้อสอบชอบออก (ส่งหรือไม่ส่ง param ไหนมาก็ไม่พัง `NullPointerException` และใส่ `query.distinct(true)` กันข้อมูลซ้ำเวลา JOIN):
* **Keyword Search ข้ามหลายคอลัมน์ (`?keyword=ford`):** ค้นหาแบบ `OR` + `LIKE` + `LOWER` ทั้งใน `productName`, `productCode`, `productVendor`, `productDescription`
* **Relation Join (`?productLine=Classic Cars`):** JOIN ข้ามตาราง `Product -> ProductLine` แบบ case-insensitive
* **Multi-Value IN List (`?productLines=Classic Cars,Motorcycles`):** รองรับการส่งหลายค่าคั่นด้วยคอมมา
* **Exact / Partial Match (`?vendor=Min Lin&scale=1:10`):** กรองฟิลด์ข้อความทั่วไป
* **Numeric Range (`?minPrice=50&maxPrice=100&minStock=10&maxStock=5000`):** กรองช่วงราคา/สต็อก พร้อมดัก `min > max` ให้คืน `400 Bad Request`
* **Boolean & Null/Not-Null Check (`?active=true&hasImage=true`):** กรอง flag และเช็กว่ามีรูปภาพ (`imageUrl IS NOT NULL AND != ''`) หรือไม่
* **Date Range (`?fromDate=2024-01-01&toDate=2025-12-31`):** กรองช่วงวันที่ `LocalDate` พร้อมดัก `fromDate > toDate` ให้คืน `400 Bad Request`

### 2.2 Pagination & Safe Sorting (`PaginationHelper.java` + `PageResponse.java`)
* รองรับทั้งแบบมาตรฐาน Spring (`?page=0&size=5&sort=buyPrice,desc`) และแบบตั้งชื่อ parameter เอง (`?sortBy=buyPrice&sortDir=desc`)
* รองรับ **Multi-Sort** (`?sort=productLine.productLine,asc&sort=buyPrice,desc`)
* บังคับ `page >= 0` และจำกัด `size` ระหว่าง `1..100`
* มี **Whitelist (`ALLOWED_SORT_FIELDS`)** ตรวจชื่อฟิลด์ก่อน sort หากส่งฟิลด์มั่วมาจะคืน `400 Bad Request` ทันที

### 2.3 Global Exception Handler (`GlobalExceptionHandler.java`)
* `400 Bad Request`: `@Valid` ไม่ผ่าน, ส่ง type ผิด (`id=abc`), ขาด `@RequestParam`, JSON พัง, หรือชื่อฟิลด์ Sort ผิด
* `401 Unauthorized` / `403 Forbidden`: ไม่มี Token หรือ Role/Scope ไม่ถึง
* `404 Not Found`: `EntityNotFoundException` / `NoSuchElementException` (หา Detail หรือ Parent ไม่เจอ)
* `409 Conflict`: `DataIntegrityViolationException` หรือรหัสซ้ำ
* `405 Method Not Allowed`: ยิง HTTP Method ผิด
* รองรับ `ResponseStatusException`: โยน status ไหน (`204`, `308`, `400`, `404`, `422` ฯลฯ) คืน status นั้นตรง ๆ ทันที

### 2.4 Bean Validation (`ProductRequest.java`)
รวม annotation ครบ: `@NotBlank`, `@NotNull`, `@Size`, `@Pattern`, `@Min`, `@Max`, `@Positive`, `@PositiveOrZero`, `@Digits`, `@PastOrPresent`

---

## 3. รายการ Endpoints พร้อมใช้

| Method | Endpoint | คำอธิบาย | สิทธิ์ที่ต้องใช้ |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | สมัครสมาชิกใหม่ | Public |
| `POST` | `/api/auth/login` | ล็อกอินรับ `accessToken` + `refreshToken` | Public |
| `GET` | `/api/auth/jwks` | ดู Public Key (JWK Set) | Public |
| `GET` | `/api/products` | ดึงรายการสินค้า + Filter ครบชุด + Pageable | `product:read` |
| `GET` | `/api/products/{code}` | ดึงรายละเอียดสินค้า (Detail) — ไม่เจอคืน `404` | `product:read` |
| `GET` | `/api/product-lines` | ดึงรายการหมวดหมู่ทั้งหมด (Parent) | `product:read` |
| `GET` | `/api/product-lines/{line}/products` | ดึงสินค้าลูกของหมวดหมู่ (Child + Pageable) | `product:read` |
| `POST` | `/api/products` | เพิ่มสินค้าใหม่ (`@Valid` -> `201 Created`) | `product:write` |
| `PUT` | `/api/products/{code}` | แก้ไขสินค้า (`@Valid` -> `200 OK`) | `product:write` |
| `DELETE` | `/api/products/{code}` | ลบสินค้า (`204 No Content`) | `product:write` |

---

## 4. ข้อมูลทดสอบ (`DataInitializer`)

| Username | Password | Roles / Authorities ใน Token | สิทธิ์ที่ทดสอบได้ |
| :--- | :--- | :--- | :--- |
| `admin` | `12345678` | `ROLE_ADMIN,product:read,product:write` | `GET`, `POST`, `PUT`, `DELETE` ได้ครบ |
| `sales` | `12345678` | `ROLE_SALES_REP,product:read` | `GET` ได้อย่างเดียว (`POST`/`PUT`/`DELETE` ติด `403`) |
| `guest` | `12345678` | `ROLE_GUEST` | เข้า `/api/products` ติด `403 Forbidden` |

---

## 5. ตัวอย่างการยิงทดสอบใน Postman / Insomnia

1. **Login:**
   `POST http://localhost:8080/api/auth/login` *(หรือ `9091` สำหรับแบบแยก)*
   ```json
   {
     "username": "admin",
     "password": "12345678"
   }
   ```
2. **ทดสอบ Filter + Pagination + Sort:**
   `GET http://localhost:8080/api/products?keyword=ford&minPrice=50&maxPrice=100&hasImage=true&page=0&size=5&sort=buyPrice,desc`
   *(แนบ Header `Authorization: Bearer <accessToken>`)*
3. **ทดสอบ Detail & Child Endpoint:**
   * `GET http://localhost:8080/api/products/S10_1949`
   * `GET http://localhost:8080/api/product-lines/Classic Cars/products?page=0&size=5`

> **หมายเหตุเปลี่ยนไปต่อ MySQL จริง:** เปิดไฟล์ `application.properties` แล้วเอาคอมเมนต์ `#` หน้า `spring.datasource.*` ของ MySQL ออก และใส่ `#` ปิดส่วน H2 แทน
