package sit.int261.classicmodelapi.spec;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import sit.int261.classicmodelapi.entity.Product;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * โครงสร้าง Dynamic Filter อิงตาม classic-model-api
 * ถ้าโจทย์เปลี่ยนชื่อฟิลด์หรือเพิ่มเงื่อนไข:
 * 1. แก้ชื่อ property ใน root.get("...") ให้ตรงกับ Entity
 * 2. ก๊อปบล็อก if (...) เพิ่มหรือลบตามเงื่อนไขใหม่
 */
public class ProductSpecification {

    public static Specification<Product> filter(
            String keyword,
            String scale,
            String vendor,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Short minStock,
            Short maxStock,
            BigDecimal minMsrp,
            BigDecimal maxMsrp
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("productName")), pattern),
                        cb.like(cb.lower(root.get("productCode")), pattern),
                        cb.like(cb.lower(root.get("productVendor")), pattern),
                        cb.like(cb.lower(root.get("productDescription").as(String.class)), pattern)
                ));
            }

            if (scale != null && !scale.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("productScale")), scale.trim().toLowerCase()));
            }

            if (vendor != null && !vendor.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("productVendor")), "%" + vendor.trim().toLowerCase() + "%"));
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

            if (minMsrp != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("msrp"), minMsrp));
            }
            if (maxMsrp != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("msrp"), maxMsrp));
            }

            return predicates.isEmpty() ? cb.conjunction() : cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
