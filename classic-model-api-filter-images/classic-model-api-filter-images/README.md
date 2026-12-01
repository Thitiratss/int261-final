# Classic Model API — Data Filtering & Model Images

ชุดโค้ดอิงตามโครง `classic-model-api` สำหรับพาร์ต **Dynamic Filtering + Pageable** และ **Endpoints ดึงรูปจาก `model-images`**

## วิธีใช้และจุดที่ปรับเวลาโจทย์เปลี่ยน
* **เปลี่ยนชื่อฟิลด์หรือเพิ่มเงื่อนไข filter:** แก้ที่ `ProductSpecification.java` (ตรง `root.get("...")` และบล็อก `if (...)`) และพารามิเตอร์ใน `ProductController.java`
* **เปลี่ยน path โฟลเดอร์รูป:** แก้ `app.images.dir` ใน `application.properties`
* **สลับฐานข้อมูลจาก H2 เป็น MySQL:** เปิดคอมเมนต์ `spring.datasource.*` ของ MySQL และปิดส่วน H2 ใน `application.properties`

## Endpoints
* `GET /api/products?keyword=...&scale=...&vendor=...&minPrice=...&maxPrice=...&minStock=...&maxStock=...&minMsrp=...&maxMsrp=...&page=0&size=10&sort=buyPrice,desc`
* `GET /api/products/{productCode}`
* `GET /api/products/{productCode}/image`
* `GET /api/product-lines/{productLine}/images/{productCode}`
* `GET /api/image-categories`
