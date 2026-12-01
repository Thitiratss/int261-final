
package sit.int261.classicmodelapi.products;

import org.springframework.data.jpa.domain.Specification;
import sit.int261.classicmodelapi.Product;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Locale;

public class ProductSpecifications {

    // ==========================================
    // 1. SEARCH TEXT
    // ==========================================

    // ค้นหาจากชื่อสินค้า หรือชื่อผู้ขาย
    public static Specification<Product> hasNameLike(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return null;
        }

        String matched = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("productName")), matched),
                cb.like(cb.lower(root.get("productVendor")), matched)
        );
    }

    // ค้นหาจากรหัสสินค้าแบบบางส่วน
    public static Specification<Product> hasProductCodeLike(String code) {

        if (code == null || code.isBlank()) {
            return null;
        }

        String matched = "%" + code.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, cb) ->
                cb.like(cb.lower(root.get("productCode")), matched);
    }

    // ค้นหาจากชื่อสินค้าอย่างเดียว
    public static Specification<Product> hasProductNameLike(String name) {

        if (name == null || name.isBlank()) {
            return null;
        }

        String matched = "%" + name.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, cb) ->
                cb.like(cb.lower(root.get("productName")), matched);
    }

    // ค้นหาจากชื่อผู้ขายอย่างเดียว
    public static Specification<Product> hasVendorLike(String vendor) {

        if (vendor == null || vendor.isBlank()) {
            return null;
        }

        String matched = "%" + vendor.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, cb) ->
                cb.like(cb.lower(root.get("productVendor")), matched);
    }

    // ค้นหาจากรายละเอียดสินค้า
    public static Specification<Product> hasDescriptionLike(String description) {

        if (description == null || description.isBlank()) {
            return null;
        }

        String matched = "%" + description.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, cb) ->
                cb.like(cb.lower(root.get("productDescription")), matched);
    }

    // ==========================================
    // 2. EXACT MATCH
    // ==========================================

    // ค้นหาจากรหัสสินค้าแบบตรงกัน
    public static Specification<Product> hasProductCode(String code) {

        if (code == null || code.isBlank()) {
            return null;
        }

        return (root, query, cb) ->
                cb.equal(root.get("productCode"), code.trim());
    }

    // ค้นหาจากชื่อสินค้าแบบตรงกัน
    public static Specification<Product> hasProductName(String name) {

        if (name == null || name.isBlank()) {
            return null;
        }

        String matched = name.trim().toLowerCase(Locale.ROOT);

        return (root, query, cb) ->
                cb.equal(cb.lower(root.get("productName")), matched);
    }

    // ค้นหาจากชื่อผู้ขายแบบตรงกัน
    public static Specification<Product> hasVendor(String vendor) {

        if (vendor == null || vendor.isBlank()) {
            return null;
        }

        String matched = vendor.trim().toLowerCase(Locale.ROOT);

        return (root, query, cb) ->
                cb.equal(cb.lower(root.get("productVendor")), matched);
    }

    // ค้นหาจาก Product Line แบบตรงกัน
    public static Specification<Product> hasProductLine(String productLine) {

        if (productLine == null || productLine.isBlank()) {
            return null;
        }

        String matched = productLine.trim().toLowerCase(Locale.ROOT);

        return (root, query, cb) ->
                cb.equal(cb.lower(root.get("productLine")), matched);
    }

    // ค้นหาจาก Product Scale แบบตรงกัน
    public static Specification<Product> hasProductScale(String productScale) {

        if (productScale == null || productScale.isBlank()) {
            return null;
        }

        String matched = productScale.trim().toLowerCase(Locale.ROOT);

        return (root, query, cb) ->
                cb.equal(cb.lower(root.get("productScale")), matched);
    }

    // ==========================================
    // 3. PRICE FILTER (buyPrice)
    // ==========================================

    // กรองช่วงราคา: มี min, max หรือทั้งคู่
    public static Specification<Product> priceBetween(
            BigDecimal min, BigDecimal max) {

        if (min == null && max == null) {
            return null;
        }

        return (root, query, cb) -> {

            if (min != null && max != null) {
                return cb.between(root.<BigDecimal>get("buyPrice"), min, max);
            }

            if (min != null) {
                return cb.greaterThanOrEqualTo(
                        root.<BigDecimal>get("buyPrice"), min);
            }

            return cb.lessThanOrEqualTo(
                    root.<BigDecimal>get("buyPrice"), max);
        };
    }

    // ราคามากกว่าค่าที่กำหนด
    public static Specification<Product> priceGreaterThan(BigDecimal price) {

        if (price == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.greaterThan(root.<BigDecimal>get("buyPrice"), price);
    }

    // ราคามากกว่าหรือเท่ากับค่าที่กำหนด
    public static Specification<Product> priceAtLeast(BigDecimal price) {

        if (price == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.<BigDecimal>get("buyPrice"), price);
    }

    // ราคาน้อยกว่าค่าที่กำหนด
    public static Specification<Product> priceLessThan(BigDecimal price) {

        if (price == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.lessThan(root.<BigDecimal>get("buyPrice"), price);
    }

    // ราคาน้อยกว่าหรือเท่ากับค่าที่กำหนด
    public static Specification<Product> priceAtMost(BigDecimal price) {

        if (price == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.lessThanOrEqualTo(root.<BigDecimal>get("buyPrice"), price);
    }

    // ==========================================
    // 4. MSRP FILTER
    // ==========================================

    // กรองช่วง MSRP
    public static Specification<Product> msrpBetween(
            BigDecimal min, BigDecimal max) {

        if (min == null && max == null) {
            return null;
        }

        return (root, query, cb) -> {

            if (min != null && max != null) {
                return cb.between(root.<BigDecimal>get("MSRP"), min, max);
            }

            if (min != null) {
                return cb.greaterThanOrEqualTo(
                        root.<BigDecimal>get("MSRP"), min);
            }

            return cb.lessThanOrEqualTo(
                    root.<BigDecimal>get("MSRP"), max);
        };
    }

    // MSRP มากกว่าหรือเท่ากับ
    public static Specification<Product> msrpAtLeast(BigDecimal min) {

        if (min == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.<BigDecimal>get("MSRP"), min);
    }

    // MSRP น้อยกว่าหรือเท่ากับ
    public static Specification<Product> msrpAtMost(BigDecimal max) {

        if (max == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.lessThanOrEqualTo(root.<BigDecimal>get("MSRP"), max);
    }

    // ==========================================
    // 5. STOCK FILTER (quantityInStock)
    // ==========================================

    // Stock มากกว่าหรือเท่ากับ
    public static Specification<Product> stockAtLeast(Integer minStock) {

        if (minStock == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(
                        root.<Short>get("quantityInStock"),
                        minStock.shortValue()
                );
    }

    // Stock น้อยกว่าหรือเท่ากับ
    public static Specification<Product> stockAtMost(Integer maxStock) {

        if (maxStock == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.lessThanOrEqualTo(
                        root.<Short>get("quantityInStock"),
                        maxStock.shortValue()
                );
    }

    // กรองช่วง Stock
    public static Specification<Product> stockBetween(
            Integer minStock, Integer maxStock) {

        if (minStock == null && maxStock == null) {
            return null;
        }

        return (root, query, cb) -> {

            if (minStock != null && maxStock != null) {
                return cb.between(
                        root.<Short>get("quantityInStock"),
                        minStock.shortValue(),
                        maxStock.shortValue()
                );
            }

            if (minStock != null) {
                return cb.greaterThanOrEqualTo(
                        root.<Short>get("quantityInStock"),
                        minStock.shortValue()
                );
            }

            return cb.lessThanOrEqualTo(
                    root.<Short>get("quantityInStock"),
                    maxStock.shortValue()
            );
        };
    }

    // สินค้าที่มีของใน Stock
    public static Specification<Product> inStockOnly() {

        return (root, query, cb) ->
                cb.greaterThan(root.<Short>get("quantityInStock"), (short) 0);
    }

    // สินค้าที่ไม่มีของใน Stock
    public static Specification<Product> outOfStockOnly() {

        return (root, query, cb) ->
                cb.equal(root.<Short>get("quantityInStock"), (short) 0);
    }

    // สินค้าที่มี Stock มากกว่า 0
    public static Specification<Product> stockGreaterThan(Integer stock) {

        if (stock == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.greaterThan(
                        root.<Short>get("quantityInStock"),
                        stock.shortValue()
                );
    }

    // ==========================================
    // 6. IN FILTER
    // ==========================================

    // ค้นหาหลาย Product Line
    public static Specification<Product> productLineIn(
            Collection<String> productLines) {

        if (productLines == null || productLines.isEmpty()) {
            return null;
        }

        return (root, query, cb) ->
                root.get("productLine").in(productLines);
    }

    // ค้นหาหลาย Vendor
    public static Specification<Product> vendorIn(
            Collection<String> vendors) {

        if (vendors == null || vendors.isEmpty()) {
            return null;
        }

        return (root, query, cb) ->
                root.get("productVendor").in(vendors);
    }

    // ค้นหาหลาย Product Scale
    public static Specification<Product> productScaleIn(
            Collection<String> scales) {

        if (scales == null || scales.isEmpty()) {
            return null;
        }

        return (root, query, cb) ->
                root.get("productScale").in(scales);
    }

    // ค้นหาหลาย Product Code
    public static Specification<Product> productCodeIn(
            Collection<String> codes) {

        if (codes == null || codes.isEmpty()) {
            return null;
        }

        return (root, query, cb) ->
                root.get("productCode").in(codes);
    }

    // ==========================================
    // 7. COMBINED CONDITIONS (OR)
    // ==========================================

    // ค้นหาจากชื่อสินค้า หรือชื่อผู้ขาย หรือรายละเอียดสินค้า
    public static Specification<Product> searchAll(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return null;
        }

        String matched = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("productCode")), matched),
                cb.like(cb.lower(root.get("productName")), matched),
                cb.like(cb.lower(root.get("productVendor")), matched),
                cb.like(cb.lower(root.get("productLine")), matched),
                cb.like(cb.lower(root.get("productScale")), matched),
                cb.like(cb.lower(root.get("productDescription")), matched)
        );
    }

}
