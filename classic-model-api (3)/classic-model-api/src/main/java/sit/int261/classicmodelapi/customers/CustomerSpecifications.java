
package sit.int261.classicmodelapi.customers;

import org.springframework.data.jpa.domain.Specification;
import sit.int261.classicmodelapi.Customer;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Locale;

public class CustomerSpecifications {

    // ==========================================
    // 1. SEARCH TEXT
    // ==========================================

    // ค้นหาชื่อลูกค้า ชื่อจริง นามสกุล หรือเบอร์โทร
    public static Specification<Customer> hasKeyword(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return null;
        }

        String matched = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("customerName")), matched),
                cb.like(cb.lower(root.get("contactFirstName")), matched),
                cb.like(cb.lower(root.get("contactLastName")), matched),
                cb.like(cb.lower(root.get("phone")), matched)
        );
    }

    // ค้นหาจากชื่อลูกค้า
    public static Specification<Customer> hasCustomerNameLike(String name) {

        if (name == null || name.isBlank()) {
            return null;
        }

        String matched = "%" + name.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, cb) ->
                cb.like(cb.lower(root.get("customerName")), matched);
    }

    // ค้นหาจากชื่อจริงหรือ นามสกุลผู้ติดต่อ
    public static Specification<Customer> hasContactNameLike(String name) {

        if (name == null || name.isBlank()) {
            return null;
        }

        String matched = "%" + name.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("contactFirstName")), matched),
                cb.like(cb.lower(root.get("contactLastName")), matched)
        );
    }

    // ค้นหาจากเบอร์โทร
    public static Specification<Customer> hasPhoneLike(String phone) {

        if (phone == null || phone.isBlank()) {
            return null;
        }

        String matched = "%" + phone.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, cb) ->
                cb.like(cb.lower(root.get("phone")), matched);
    }

    // ค้นหาจากที่อยู่บรรทัดที่ 1
    public static Specification<Customer> hasAddressLike(String address) {

        if (address == null || address.isBlank()) {
            return null;
        }

        String matched = "%" + address.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, cb) ->
                cb.like(cb.lower(root.get("addressLine1")), matched);
    }

    // ค้นหาจากที่อยู่บรรทัดที่ 2
    public static Specification<Customer> hasAddressLine2Like(String address) {

        if (address == null || address.isBlank()) {
            return null;
        }

        String matched = "%" + address.trim().toLowerCase(Locale.ROOT) + "%";

        return (root, query, cb) ->
                cb.like(cb.lower(root.get("addressLine2")), matched);
    }

    // ==========================================
    // 2. EXACT MATCH
    // ==========================================

    // ค้นหาจาก Customer ID
    public static Specification<Customer> hasCustomerId(Integer id) {

        if (id == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.equal(root.get("id"), id);
    }

    // ค้นหาจากชื่อลูกค้าแบบตรงกัน
    public static Specification<Customer> hasCustomerName(String name) {

        if (name == null || name.isBlank()) {
            return null;
        }

        String matched = name.trim().toLowerCase(Locale.ROOT);

        return (root, query, cb) ->
                cb.equal(cb.lower(root.get("customerName")), matched);
    }

    // ค้นหาจากเบอร์โทรแบบตรงกัน
    public static Specification<Customer> hasPhone(String phone) {

        if (phone == null || phone.isBlank()) {
            return null;
        }

        return (root, query, cb) ->
                cb.equal(root.get("phone"), phone.trim());
    }

    // ค้นหาจากเมือง
    public static Specification<Customer> hasCity(String city) {

        if (city == null || city.isBlank()) {
            return null;
        }

        String matched = city.trim().toLowerCase(Locale.ROOT);

        return (root, query, cb) ->
                cb.equal(cb.lower(root.get("city")), matched);
    }

    // ค้นหาจากรัฐ / จังหวัด
    public static Specification<Customer> hasState(String state) {

        if (state == null || state.isBlank()) {
            return null;
        }

        String matched = state.trim().toLowerCase(Locale.ROOT);

        return (root, query, cb) ->
                cb.equal(cb.lower(root.get("state")), matched);
    }

    // ค้นหาจากประเทศ โดยไม่สนตัวพิมพ์เล็ก-ใหญ่
    public static Specification<Customer> hasCountry(String country) {

        if (country == null || country.isBlank()) {
            return null;
        }

        String matched = country.trim().toLowerCase(Locale.ROOT);

        return (root, query, cb) ->
                cb.equal(cb.lower(root.get("country")), matched);
    }


    // ค้นหาจาก Postal Code
    public static Specification<Customer> hasPostalCode(String postalCode) {

        if (postalCode == null || postalCode.isBlank()) {
            return null;
        }

        return (root, query, cb) ->
                cb.equal(root.get("postalCode"), postalCode.trim());
    }

    // ==========================================
    // 3. CREDIT LIMIT FILTER
    // ==========================================

    // กรองช่วง Credit Limit
    public static Specification<Customer> creditLimitBetween(
            BigDecimal min, BigDecimal max) {

        if (min == null && max == null) {
            return null;
        }

        return (root, query, cb) -> {

            if (min != null && max != null) {
                return cb.between(
                        root.<BigDecimal>get("creditLimit"), min, max);
            }

            if (min != null) {
                return cb.greaterThanOrEqualTo(
                        root.<BigDecimal>get("creditLimit"), min);
            }

            return cb.lessThanOrEqualTo(
                    root.<BigDecimal>get("creditLimit"), max);
        };
    }

    // Credit Limit มากกว่าค่าที่กำหนด
    public static Specification<Customer> creditLimitGreaterThan(
            BigDecimal limit) {

        if (limit == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.greaterThan(root.<BigDecimal>get("creditLimit"), limit);
    }

    // Credit Limit มากกว่าหรือเท่ากับ
    public static Specification<Customer> creditLimitAtLeast(
            BigDecimal limit) {

        if (limit == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(
                        root.<BigDecimal>get("creditLimit"), limit);
    }

    // Credit Limit น้อยกว่าค่าที่กำหนด
    public static Specification<Customer> creditLimitLessThan(
            BigDecimal limit) {

        if (limit == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.lessThan(root.<BigDecimal>get("creditLimit"), limit);
    }

    // Credit Limit น้อยกว่าหรือเท่ากับ
    public static Specification<Customer> creditLimitAtMost(
            BigDecimal limit) {

        if (limit == null) {
            return null;
        }

        return (root, query, cb) ->
                cb.lessThanOrEqualTo(
                        root.<BigDecimal>get("creditLimit"), limit);
    }

    // ลูกค้าที่มี Credit Limit
    public static Specification<Customer> hasCreditLimit() {

        return (root, query, cb) ->
                cb.isNotNull(root.get("creditLimit"));
    }

    // ลูกค้าที่ไม่มี Credit Limit
    public static Specification<Customer> hasNoCreditLimit() {

        return (root, query, cb) ->
                cb.isNull(root.get("creditLimit"));
    }

    // ==========================================
    // 4. IN FILTER
    // ==========================================

    // ค้นหาหลายประเทศ
    public static Specification<Customer> countryIn(
            Collection<String> countries) {

        if (countries == null || countries.isEmpty()) {
            return null;
        }

        return (root, query, cb) ->
                root.get("country").in(countries);
    }

    // ค้นหาหลายเมือง
    public static Specification<Customer> cityIn(
            Collection<String> cities) {

        if (cities == null || cities.isEmpty()) {
            return null;
        }

        return (root, query, cb) ->
                root.get("city").in(cities);
    }

    // ค้นหาหลาย Customer ID
    public static Specification<Customer> customerIdIn(
            Collection<Integer> ids) {

        if (ids == null || ids.isEmpty()) {
            return null;
        }

        return (root, query, cb) ->
                root.get("id").in(ids);
    }

    // ==========================================
    // 5. NULL FILTER
    // ==========================================

    // ลูกค้าที่มี State
    public static Specification<Customer> hasStateValue() {

        return (root, query, cb) ->
                cb.isNotNull(root.get("state"));
    }

    // ลูกค้าที่ไม่มี State
    public static Specification<Customer> hasNoState() {

        return (root, query, cb) ->
                cb.isNull(root.get("state"));
    }

    // ลูกค้าที่มี Postal Code
    public static Specification<Customer> hasPostalCodeValue() {

        return (root, query, cb) ->
                cb.isNotNull(root.get("postalCode"));
    }

    // ลูกค้าที่ไม่มี Postal Code
    public static Specification<Customer> hasNoPostalCode() {

        return (root, query, cb) ->
                cb.isNull(root.get("postalCode"));
    }



}
