package sit.int204.filterlab.controller;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sit.int204.filterlab.dto.PageResponse;
import sit.int204.filterlab.dto.ProductFilterCriteria;
import sit.int204.filterlab.dto.ProductResponse;
import sit.int204.filterlab.entity.Brand;
import sit.int204.filterlab.repository.BrandRepository;
import sit.int204.filterlab.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class ProductController {

    private final ProductService productService;
    private final BrandRepository brandRepository;

    public ProductController(ProductService productService, BrandRepository brandRepository) {
        this.productService = productService;
        this.brandRepository = brandRepository;
    }

    // GET /api/v1/products?keyword=pro&category=FLAGSHIP&minPrice=30000&page=0&size=5&sort=price,desc
    @GetMapping("/products")
    public ResponseEntity<PageResponse<ProductResponse>> getProducts(
            @ModelAttribute ProductFilterCriteria criteria, Pageable pageable) {
        return ResponseEntity.ok(PageResponse.of(productService.searchProducts(criteria, pageable)));
    }

    @GetMapping("/products/premium-available")
    public List<ProductResponse> premiumAvailable() {
        return productService.findPremiumAvailable();
    }

    @GetMapping("/brands")
    public List<Brand> getBrands() {
        return brandRepository.findAll();
    }
}
