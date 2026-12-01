package sit.int261.finalexam.spec;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import sit.int261.finalexam.entity.Product;
import sit.int261.finalexam.entity.ProductLine;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * รวมทุก Pattern ของ Dynamic Filtering ที่ออกสอบบ่อย:
 * 1. Keyword search ข้ามหลายคอลัมน์ (OR + LIKE ignore-case)
 * 2. Exact match / IgnoreCase match (เช่น vendor, scale)
 * 3. Relation Join (เช่น กรองตาม productLine.productLine หรือ imageUrl != null)
 * 4. Multi-value IN list (เช่น ?productLines=Classic Cars,Motorcycles)
 * 5. Range ตัวเลข (minPrice / maxPrice / minStock / maxStock)
 * 6. Range วันที่ (fromDate / toDate)
 * 7. Boolean flag (เช่น active=true / hasImage=true)
 * 8. Null / Not-Null check
 */
public class ProductSpecification {

    public static Specification<Product> buildFilter(
            String keyword,
            String productLine,
            List<String> productLines,
            String vendor,
            String scale,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Integer minStock,
            Integer maxStock,
            Boolean active,
            Boolean hasImage,
            LocalDate fromDate,
            LocalDate toDate
    ) {
        return (root, query, cb) -> {
            // ป้องกัน duplicate rows เวลา JOIN แล้วใช้ distinct
            if (query != null && query.getResultType() != Long.class && query.getResultType() != long.class) {
                query.distinct(true);
            }

            List<Predicate> predicates = new ArrayList<>();

            // 1. Keyword Search ข้ามหลายฟิลด์ (OR + LIKE case-insensitive)
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("productName")), pattern),
                        cb.like(cb.lower(root.get("productCode")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("productVendor"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("productDescription"), "")), pattern)
                ));
            }

            // 2. กรอง Relation (ManyToOne -> ProductLine) แบบค่าเดียว
            if (productLine != null && !productLine.isBlank()) {
                Join<Product, ProductLine> lineJoin = root.join("productLine", JoinType.LEFT);
                predicates.add(cb.equal(
                        cb.lower(lineJoin.get("productLine")),
                        productLine.trim().toLowerCase()
                ));
            }

            // 3. กรอง Relation แบบหลายค่า (IN clause: ?productLines=Cars,Ships)
            if (productLines != null && !productLines.isEmpty()) {
                List<String> normalized = productLines.stream()
                        .filter(s -> s != null && !s.isBlank())
                        .map(s -> s.trim().toLowerCase())
                        .toList();
                if (!normalized.isEmpty()) {
                    Join<Product, ProductLine> lineJoin = root.join("productLine", JoinType.LEFT);
                    predicates.add(cb.lower(lineJoin.get("productLine")).in(normalized));
                }
            }

            // 4. Exact / Case-insensitive match บนฟิลด์ทั่วไป
            if (vendor != null && !vendor.isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("productVendor")),
                        "%" + vendor.trim().toLowerCase() + "%"
                ));
            }
            if (scale != null && !scale.isBlank()) {
                predicates.add(cb.equal(
                        cb.lower(root.get("productScale")),
                        scale.trim().toLowerCase()
                ));
            }

            // 5. Range ตัวเลข (ราคา & สต็อก) - ป้องกัน min > max
            if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
                throw new IllegalArgumentException("minPrice must not be greater than maxPrice");
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("buyPrice"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("buyPrice"), maxPrice));
            }
            if (minStock != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("quantityInStock"), minStock));
            }
            if (maxStock != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("quantityInStock"), maxStock));
            }

            // 6. Boolean flag & Null check (เช่น เฉพาะที่มีรูปภาพใน ProductLine)
            if (active != null) {
                predicates.add(cb.equal(root.get("active"), active));
            }
            if (hasImage != null) {
                Join<Product, ProductLine> lineJoin = root.join("productLine", JoinType.LEFT);
                if (hasImage) {
                    predicates.add(cb.and(
                            cb.isNotNull(lineJoin.get("imageUrl")),
                            cb.notEqual(cb.trim(lineJoin.get("imageUrl")), "")
                    ));
                } else {
                    predicates.add(cb.or(
                            cb.isNull(lineJoin.get("imageUrl")),
                            cb.equal(cb.trim(lineJoin.get("imageUrl")), "")
                    ));
                }
            }

            // 7. Range วันที่ (LocalDate)
            if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
                throw new IllegalArgumentException("fromDate must not be after toDate");
            }
            if (fromDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("releaseDate"), fromDate));
            }
            if (toDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("releaseDate"), toDate));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
