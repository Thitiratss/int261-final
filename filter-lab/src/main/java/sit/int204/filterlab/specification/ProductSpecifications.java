package sit.int204.filterlab.specification;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import sit.int204.filterlab.entity.Brand;
import sit.int204.filterlab.entity.Product;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Reusable "building blocks" for filtering Product.
 * GOLDEN RULE: if the input is empty -> return null -> Spring Data ignores this condition.
 *
 * Specification<T> = (root, query, cb) -> Predicate
 *   root  = the entity being queried  (FROM Product p)
 *   query = the query structure        (distinct, orderBy ...)
 *   cb    = CriteriaBuilder            (equal, like, between, ...)
 *
 * Check your work: run ProductSpecificationsTest (src/test/java).
 */
public final class ProductSpecifications {

    private ProductSpecifications() { }

    // ===== Ex 0 (worked example in the lesson) =====
    // category = :category  (ignore when null/blank)
    // ใช้สำหรับค้นหาสินค้าตามหมวดหมู่ที่ระบุ เช่น PHONE, LAPTOP, FOLDABLE
    //Ex 0 มีการแปลงค่าเป็นตัวพิมพ์ใหญ่ด้วย toUpperCase()
    public static Specification<Product> hasCategory(String category) {
        return (root, query, cb) -> {
            // TODO Ex0
            if (category == null || category.isBlank()) return null;   // กฎทอง: ว่าง = ข้าม
            return cb.equal(root.get("category"), category.trim().toUpperCase());
        };
    }

    // ===== Ex 1 =====
    // status = :status  (ignore when null/blank)
    // ใช้สำหรับกรองสินค้าตามสถานะ เช่น ACTIVE, INACTIVE, OUT_OF_STOCK
    public static Specification<Product> hasStatus(String status) {
        return (root, query, cb) -> {
            // TODO Ex1
            if(status == null || status.isBlank()) return null; //status.isBlank() คือเป็นค่าว่างหรือมีแต่ช่องว่าง
            return cb.equal(root.get("status"), status);
        };
    }

    // ===== Ex 2 =====
    // lower(name) LIKE %keyword%  OR  lower(sku) LIKE %keyword%
    // trim + lowercase the keyword. Hint: cb.or(p1, p2)
    // ใช้สำหรับค้นหาสินค้าจากชื่อหรือ SKU โดยไม่สนตัวพิมพ์เล็กและใหญ่
    public static Specification<Product> hasNameLike(String keyword) {
        return (root, query, cb) -> {
            // TODO Ex2
            if(keyword == null || keyword.isBlank()) return null;

            String search = "%" + keyword.trim().toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("name")), search),
                    cb.like(cb.lower(root.get("sku")), search)
            );
        };
    }

    // ===== Ex 3 =====
    // product.brand.id = :brandId   Hint: root.get("brand").get("id")
    // ใช้สำหรับค้นหาสินค้าตาม ID ของ Brand
    public static Specification<Product> hasBrand(Long brandId) {
        return (root, query, cb) -> {
            // TODO Ex3
            if(brandId == null || brandId == 0) return null;
            return cb.equal(root.get("brand").get("id"), brandId); // คือการเข้าถึง Field ที่อยู่ใน Entity ที่สัมพันธ์กัน
        };
    }

    // ===== Ex 4 =====
    // 4 cases: none / both / min only / max only
    // ใช้สำหรับค้นหาสินค้าตามช่วงราคา กรองราคาด้วย min และ max
    // null null ไม่กรอง
    public static Specification<Product> priceBetween(BigDecimal min, BigDecimal max) {
        return (root, query, cb) -> {
            // TODO Ex4
            if(min != null && max != null) return cb.between(root.get("price"), min, max);
            if(min != null){
                return cb.greaterThanOrEqualTo(root.get("price"), min);
            }
            if(max != null){
                return cb.lessThanOrEqualTo(root.get("price"), max);
            }
            return null;
        };
    }

    // ===== Ex 5 =====
    // only when inStock == TRUE  ->  stockQuantity > 0
    // (false or null = do not filter)
    public static Specification<Product> inStockOnly(Boolean inStock) {
        return (root, query, cb) -> {
            // TODO Ex5
            if(inStock == null || !inStock) return null;

            return cb.greaterThan(root.get("stockQuantity"), 0);
        };
    }

    // ===== Ex 6 =====
    // releaseDate between from..to (same 4 cases as Ex4)
    // ใช้สำหรับค้นหาสินค้าตามช่วงวันที่วางจำหน่าย
    public static Specification<Product> releasedBetween(LocalDate from, LocalDate to) {
        return (root, query, cb) -> {
            // TODO Ex6
            if(from != null && to != null){
                return cb.between(root.get("releaseDate"), from, to);
            }
            if(from != null){
                return cb.greaterThanOrEqualTo(root.get("releaseDate"), from);
            }
            if(to != null){
                return cb.lessThanOrEqualTo(root.get("releaseDate"), to);
            }
            return null;
        };
    }

    // ===== Ex 7 =====
    // category IN (:categories)  (ignore when null or empty list)
    // ใช้สำหรับกรองสินค้าที่อยู่ในหมวดหมู่ใดหมวดหมู่หนึ่งจาก List ที่ส่งเข้ามา
    public static Specification<Product> categoryIn(List<String> categories) {
        return (root, query, cb) -> {
            // TODO Ex7
            if(categories == null || categories.isEmpty()) return null;

            return root.get("category").in(categories);
        };
    }

    // ===== Ex 8 =====
    // JOIN brand b  WHERE lower(b.countryOfOrigin) = lower(:country)
    // Hint: Join<Product, Brand> brandJoin = root.join("brand", JoinType.INNER);
    // ใช้สำหรับค้นหาสินค้าจากประเทศต้นกำเนิดของ Brand
    public static Specification<Product> hasBrandCountry(String country) {
        return (root, query, cb) -> {
            // TODO Ex8
            if (country == null || country.isBlank()) {
                return null;
            }

            Join<Product, Brand> brandJoin =
                    root.join("brand", JoinType.INNER);

            return cb.equal(
                    cb.lower(brandJoin.get("countryOfOrigin")),
                    country.trim().toLowerCase()
            );
        };
    }

    // ===== Ex 10 =====
    // (price >= 40000 OR category = FOLDABLE) AND NOT (status = OUT_OF_STOCK)
    // Reuse the blocks above with .or(...), .and(...), Specification.not(...)
    // ใช้สำหรับค้นหาสินค้าพรีเมียมที่ยังไม่หมดสต็อก
    //
    //แยกโจทย์เป็น 3 เงื่อนไขก่อน
    //
    //เงื่อนไขที่ 1: ราคาอย่างน้อย 40,000 เงื่อนไขที่ 2: เป็นสินค้า FOLDABLE  เงื่อนไขที่ 3: สถานะไม่ใช่ OUT_OF_STOCK
    public static Specification<Product> premiumAvailable() {
        // TODO Ex10
        Specification<Product> expensive =
                (root, query, cb) ->
                        cb.greaterThanOrEqualTo(
                                root.get("price"),
                                new BigDecimal("40000")
                        );

        Specification<Product> foldable =
                (root, query, cb) ->
                        cb.equal(root.get("category"), "FOLDABLE");

        Specification<Product> outOfStock =
                (root, query, cb) ->
                        cb.equal(root.get("status"), "OUT_OF_STOCK");

        return expensive.or(foldable)
                .and(Specification.not(outOfStock));
    }
}
