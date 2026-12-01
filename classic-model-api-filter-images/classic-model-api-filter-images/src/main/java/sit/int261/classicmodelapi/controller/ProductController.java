package sit.int261.classicmodelapi.controller;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sit.int261.classicmodelapi.entity.Product;
import sit.int261.classicmodelapi.repository.ProductRepository;
import sit.int261.classicmodelapi.spec.ProductSpecification;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductRepository productRepository;

    @GetMapping
    public ResponseEntity<Page<Product>> getAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String scale,
            @RequestParam(required = false) String vendor,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Short minStock,
            @RequestParam(required = false) Short maxStock,
            @RequestParam(required = false) BigDecimal minMsrp,
            @RequestParam(required = false) BigDecimal maxMsrp,
            Pageable pageable
    ) {
        Specification<Product> spec = ProductSpecification.filter(
                keyword, scale, vendor, minPrice, maxPrice, minStock, maxStock, minMsrp, maxMsrp
        );
        return ResponseEntity.ok(productRepository.findAll(spec, pageable));
    }

    @GetMapping("/{productCode}")
    public ResponseEntity<Product> getById(@PathVariable String productCode) {
        Product product = productRepository.findById(productCode)
                .orElseThrow(() -> new EntityNotFoundException("Product not found: " + productCode));
        return ResponseEntity.ok(product);
    }
}
