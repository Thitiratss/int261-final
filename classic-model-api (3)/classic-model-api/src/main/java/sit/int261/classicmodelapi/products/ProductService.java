
package sit.int261.classicmodelapi.products;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sit.int261.classicmodelapi.Product;

import static sit.int261.classicmodelapi.products.ProductSpecifications.*;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    // ==========================================
    // 1. SEARCH ALL + FILTER + PAGINATION
    // ==========================================

    public Page<Product> searchProducts(
            ProductQueryDto c, Pageable pageable) {

        Specification<Product> spec =
                Specification.<Product>where(hasNameLike(c.getKeyword()))
                        .and(priceBetween(c.getMinPrice(), c.getMaxPrice()))
                        .and(stockAtLeast(c.getMinStock()))
                        .and(hasProductLine(c.getProductLine()));

        return productRepository.findAll(spec, pageable);
    }

    // ==========================================
    // 2. GET PRODUCT BY PRODUCT CODE
    // ==========================================

    public Product getProductByCode(String productCode) {

        return productRepository.findById(productCode)
                .orElseThrow(() ->
                        new RuntimeException("Product not found: " + productCode));
    }

    // ==========================================
    // 3. SEARCH BY PRODUCT NAME
    // ==========================================

    public Page<Product> searchByName(
            String keyword, Pageable pageable) {

        Specification<Product> spec = hasProductNameLike(keyword);

        return productRepository.findAll(spec, pageable);
    }

    // ==========================================
    // 4. SEARCH BY VENDOR
    // ==========================================

    public Page<Product> searchByVendor(
            String vendor, Pageable pageable) {

        Specification<Product> spec = hasVendorLike(vendor);

        return productRepository.findAll(spec, pageable);
    }

    // ==========================================
    // 5. FILTER BY PRODUCT LINE
    // ==========================================

    public Page<Product> searchByProductLine(
            String productLine, Pageable pageable) {

        Specification<Product> spec = hasProductLine(productLine);

        return productRepository.findAll(spec, pageable);
    }

    // ==========================================
    // 6. FILTER BY PRICE RANGE
    // ==========================================

    public Page<Product> searchByPrice(
            java.math.BigDecimal min,
            java.math.BigDecimal max,
            Pageable pageable) {

        Specification<Product> spec = priceBetween(min, max);

        return productRepository.findAll(spec, pageable);
    }

    // ==========================================
    // 7. FILTER BY STOCK
    // ==========================================

    public Page<Product> searchByStock(
            Integer minStock, Pageable pageable) {

        Specification<Product> spec = stockAtLeast(minStock);

        return productRepository.findAll(spec, pageable);
    }

    // ==========================================
    // 8. GET PRODUCTS IN STOCK
    // ==========================================

    public Page<Product> findInStock(Pageable pageable) {

        Specification<Product> spec = inStockOnly();

        return productRepository.findAll(spec, pageable);
    }

    // ==========================================
    // 9. GET OUT OF STOCK PRODUCTS
    // ==========================================

    public Page<Product> findOutOfStock(Pageable pageable) {

        Specification<Product> spec = outOfStockOnly();

        return productRepository.findAll(spec, pageable);
    }
}
