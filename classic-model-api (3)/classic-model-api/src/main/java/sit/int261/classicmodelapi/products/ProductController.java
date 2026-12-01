
package sit.int261.classicmodelapi.products;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sit.int261.classicmodelapi.Product;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // ==========================================
    // 1. GET ALL PRODUCTS + FILTER + PAGINATION
    // ==========================================

    // GET /api/products
    // GET /api/products?keyword=classic
    // GET /api/products?minPrice=50&maxPrice=100
    // GET /api/products?minStock=100
    // GET /api/products?productLine=Classic Cars
    @GetMapping
    public ResponseEntity<?> getProducts(
            @ModelAttribute ProductQueryDto criteria,
            @PageableDefault(size = 10, sort = "productCode",
                    direction = Sort.Direction.ASC) Pageable pageable) {

        return ResponseEntity.ok(
                productService.searchProducts(criteria, pageable)
        );
    }

    // ==========================================
    // 2. GET PRODUCT BY PRODUCT CODE
    // ==========================================

    // GET /api/products/S10_1678
    @GetMapping("/{productCode}")
    public ResponseEntity<Product> getProductByCode(
            @PathVariable String productCode) {

        return ResponseEntity.ok(
                productService.getProductByCode(productCode)
        );
    }

    // ==========================================
    // 3. SEARCH BY PRODUCT NAME
    // ==========================================

    // GET /api/products/search/name?keyword=Ferrari
    @GetMapping("/search/name")
    public ResponseEntity<?> searchByName(
            @RequestParam String keyword,
            Pageable pageable) {

        return ResponseEntity.ok(
                productService.searchByName(keyword, pageable)
        );
    }

    // ==========================================
    // 4. SEARCH BY VENDOR
    // ==========================================

    // GET /api/products/search/vendor?vendor=Classic
    @GetMapping("/search/vendor")
    public ResponseEntity<?> searchByVendor(
            @RequestParam String vendor,
            Pageable pageable) {

        return ResponseEntity.ok(
                productService.searchByVendor(vendor, pageable)
        );
    }

    // ==========================================
    // 5. FILTER BY PRODUCT LINE
    // ==========================================

    // GET /api/products/line?productLine=Classic Cars
    @GetMapping("/line")
    public ResponseEntity<?> getProductsByLine(
            @RequestParam String productLine,
            Pageable pageable) {

        return ResponseEntity.ok(
                productService.searchByProductLine(productLine, pageable)
        );
    }

    // ==========================================
    // 6. FILTER BY PRICE RANGE
    // ==========================================

    // GET /api/products/price?min=50&max=100
    @GetMapping("/price")
    public ResponseEntity<?> getProductsByPrice(
            @RequestParam(required = false) BigDecimal min,
            @RequestParam(required = false) BigDecimal max,
            Pageable pageable) {

        return ResponseEntity.ok(
                productService.searchByPrice(min, max, pageable)
        );
    }

    // ==========================================
    // 7. FILTER BY STOCK
    // ==========================================

    // GET /api/products/stock?minStock=100
    @GetMapping("/stock")
    public ResponseEntity<?> getProductsByStock(
            @RequestParam Integer minStock,
            Pageable pageable) {

        return ResponseEntity.ok(
                productService.searchByStock(minStock, pageable)
        );
    }

    // ==========================================
    // 8. GET PRODUCTS IN STOCK
    // ==========================================

    // GET /api/products/in-stock
    @GetMapping("/in-stock")
    public ResponseEntity<?> getInStockProducts(Pageable pageable) {

        return ResponseEntity.ok(
                productService.findInStock(pageable)
        );
    }

    // ==========================================
    // 9. GET OUT OF STOCK PRODUCTS
    // ==========================================

    // GET /api/products/out-of-stock
    @GetMapping("/out-of-stock")
    public ResponseEntity<?> getOutOfStockProducts(Pageable pageable) {

        return ResponseEntity.ok(
                productService.findOutOfStock(pageable)
        );
    }
}
