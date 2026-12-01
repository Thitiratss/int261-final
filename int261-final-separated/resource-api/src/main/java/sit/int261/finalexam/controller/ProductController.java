package sit.int261.finalexam.controller;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import sit.int261.finalexam.dto.PageResponse;
import sit.int261.finalexam.dto.ProductRequest;
import sit.int261.finalexam.entity.Product;
import sit.int261.finalexam.entity.ProductLine;
import sit.int261.finalexam.repository.ProductLineRepository;
import sit.int261.finalexam.repository.ProductRepository;
import sit.int261.finalexam.spec.ProductSpecification;
import sit.int261.finalexam.util.PaginationHelper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;
    private final ProductLineRepository productLineRepository;

    // รายชื่อฟิลด์ที่อนุญาตให้ Sort (เพิ่ม/ลดตาม Entity ในข้อสอบ)
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "productCode", "productName", "productScale", "productVendor",
            "quantityInStock", "buyPrice", "msrp", "releaseDate", "productLine.productLine"
    );

    /**
     * 1. GET /api/products : Dynamic Filter + Pagination + Multi-Sort
     * รองรับทั้ง ?page=0&size=5&sort=buyPrice,desc และ ?sortBy=buyPrice&sortDir=desc
     */
    @GetMapping("/products")
    public ResponseEntity<PageResponse<Product>> getProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String productLine,
            @RequestParam(required = false) List<String> productLines,
            @RequestParam(required = false) String vendor,
            @RequestParam(required = false) String scale,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer minStock,
            @RequestParam(required = false) Integer maxStock,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Boolean hasImage,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String[] sort,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir
    ) {
        Pageable pageable = PaginationHelper.buildPageable(
                page, size, sort, sortBy, sortDir, "productCode", ALLOWED_SORT_FIELDS
        );

        Specification<Product> spec = Specification.where(
                ProductSpecification.buildFilter(
                        keyword, productLine, productLines, vendor, scale,
                        minPrice, maxPrice, minStock, maxStock,
                        active, hasImage, fromDate, toDate
                )
        );

        Page<Product> result = productRepository.findAll(spec, pageable);
        return ResponseEntity.ok(PageResponse.from(result));
    }

    /**
     * 2. GET /api/products/{code} : Detail Endpoint (ไม่เจอคืน 404)
     */
    @GetMapping("/products/{code}")
    public ResponseEntity<Product> getProductDetail(@PathVariable String code) {
        Product product = productRepository.findById(code)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + code));
        return ResponseEntity.ok(product);
    }

    /**
     * 3. GET /api/product-lines : ดึงรายการแม่ทั้งหมด
     */
    @GetMapping("/product-lines")
    public ResponseEntity<List<ProductLine>> getAllProductLines() {
        return ResponseEntity.ok(productLineRepository.findAll());
    }

    /**
     * 4. GET /api/product-lines/{line}/products : ดึงข้อมูลลูก (Child Endpoint) พร้อมแบ่งหน้า
     */
    @GetMapping("/product-lines/{line}/products")
    public ResponseEntity<PageResponse<Product>> getProductsByLine(
            @PathVariable String line,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String[] sort
    ) {
        if (!productLineRepository.existsById(line)) {
            throw new EntityNotFoundException("ProductLine not found: " + line);
        }
        Pageable pageable = PaginationHelper.buildPageable(
                page, size, sort, null, null, "productCode", ALLOWED_SORT_FIELDS
        );
        return ResponseEntity.ok(PageResponse.from(
                productRepository.findByProductLine_ProductLineIgnoreCase(line, pageable)
        ));
    }

    /**
     * 5. POST /api/products : สร้างข้อมูลใหม่ + @Valid (คืน 201 Created)
     */
    @PostMapping("/products")
    @PreAuthorize("hasAuthority('SCOPE_product:write') or hasAuthority('product:write') or hasRole('ADMIN')")
    public ResponseEntity<Product> createProduct(@Valid @RequestBody ProductRequest req) {
        if (productRepository.existsById(req.getProductCode())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate productCode: " + req.getProductCode());
        }
        ProductLine line = productLineRepository.findById(req.getProductLine())
                .orElseThrow(() -> new EntityNotFoundException("ProductLine not found: " + req.getProductLine()));

        Product product = Product.builder()
                .productCode(req.getProductCode())
                .productName(req.getProductName())
                .productLine(line)
                .productScale(req.getProductScale())
                .productVendor(req.getProductVendor())
                .productDescription(req.getProductDescription())
                .quantityInStock(req.getQuantityInStock())
                .buyPrice(req.getBuyPrice())
                .msrp(req.getMsrp())
                .active(req.getActive() != null ? req.getActive() : true)
                .releaseDate(req.getReleaseDate())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(productRepository.save(product));
    }

    /**
     * 6. PUT /api/products/{code} : แก้ไขข้อมูล + @Valid (คืน 200 OK)
     */
    @PutMapping("/products/{code}")
    @PreAuthorize("hasAuthority('SCOPE_product:write') or hasAuthority('product:write') or hasRole('ADMIN')")
    public ResponseEntity<Product> updateProduct(
            @PathVariable String code,
            @Valid @RequestBody ProductRequest req
    ) {
        Product existing = productRepository.findById(code)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + code));

        ProductLine line = productLineRepository.findById(req.getProductLine())
                .orElseThrow(() -> new EntityNotFoundException("ProductLine not found: " + req.getProductLine()));

        existing.setProductName(req.getProductName());
        existing.setProductLine(line);
        existing.setProductScale(req.getProductScale());
        existing.setProductVendor(req.getProductVendor());
        existing.setProductDescription(req.getProductDescription());
        existing.setQuantityInStock(req.getQuantityInStock());
        existing.setBuyPrice(req.getBuyPrice());
        existing.setMsrp(req.getMsrp());
        if (req.getActive() != null) existing.setActive(req.getActive());
        existing.setReleaseDate(req.getReleaseDate());

        return ResponseEntity.ok(productRepository.save(existing));
    }

    /**
     * 7. DELETE /api/products/{code} : ลบข้อมูล (คืน 204 No Content ตามมาตรฐาน REST)
     */
    @DeleteMapping("/products/{code}")
    @PreAuthorize("hasAuthority('SCOPE_product:write') or hasAuthority('product:write') or hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProduct(@PathVariable String code) {
        if (!productRepository.existsById(code)) {
            throw new EntityNotFoundException("Product not found: " + code);
        }
        productRepository.deleteById(code);
        return ResponseEntity.noContent().build();
    }
}
