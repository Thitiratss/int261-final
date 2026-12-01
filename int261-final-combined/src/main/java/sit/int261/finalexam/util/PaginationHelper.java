package sit.int261.finalexam.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * ตัวช่วยสร้าง Pageable ที่ดักทุกท่าที่ข้อสอบชอบออก:
 * - รองรับทั้ง ?page=0&size=10&sort=buyPrice,desc
 * - รองรับ ?sortBy=buyPrice&sortDir=desc (กรณีโจทย์ตั้งชื่อ param เอง)
 * - รองรับ multi-sort เช่น ?sort=productLine,asc&sort=buyPrice,desc
 * - จำกัด page >= 0 และ size อยู่ในช่วง 1..100 ป้องกันยิง size=999999
 * - ตรวจ whitelist ของ field ที่อนุญาตให้ sort (กัน PropertyReferenceException)
 */
public class PaginationHelper {

    public static Pageable buildPageable(
            int page,
            int size,
            String[] sort,
            String sortBy,
            String sortDir,
            String defaultSortField,
            Set<String> allowedSortFields
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = (size <= 0) ? 10 : Math.min(size, 100);

        List<Sort.Order> orders = new ArrayList<>();

        if (sortBy != null && !sortBy.isBlank()) {
            validateField(sortBy, allowedSortFields);
            Sort.Direction dir = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
            orders.add(new Sort.Order(dir, sortBy.trim()));
        } else if (sort != null && sort.length > 0) {
            // รองรับทั้งรูปแบบ ["buyPrice,desc"] และ ["buyPrice", "desc"]
            if (sort.length == 2 && !sort[0].contains(",")
                    && ("asc".equalsIgnoreCase(sort[1]) || "desc".equalsIgnoreCase(sort[1]))) {
                validateField(sort[0], allowedSortFields);
                Sort.Direction dir = "desc".equalsIgnoreCase(sort[1]) ? Sort.Direction.DESC : Sort.Direction.ASC;
                orders.add(new Sort.Order(dir, sort[0].trim()));
            } else {
                for (String s : sort) {
                    if (s == null || s.isBlank()) continue;
                    String[] parts = s.split(",");
                    String field = parts[0].trim();
                    validateField(field, allowedSortFields);
                    Sort.Direction dir = (parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim()))
                            ? Sort.Direction.DESC : Sort.Direction.ASC;
                    orders.add(new Sort.Order(dir, field));
                }
            }
        }

        if (orders.isEmpty() && defaultSortField != null && !defaultSortField.isBlank()) {
            orders.add(new Sort.Order(Sort.Direction.ASC, defaultSortField));
        }

        return PageRequest.of(safePage, safeSize, orders.isEmpty() ? Sort.unsorted() : Sort.by(orders));
    }

    private static void validateField(String field, Set<String> allowedFields) {
        if (allowedFields != null && !allowedFields.isEmpty() && !allowedFields.contains(field)) {
            throw new IllegalArgumentException("Invalid sort field: '" + field + "'. Allowed: " + allowedFields);
        }
    }
}
