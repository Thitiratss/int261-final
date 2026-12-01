package sit.int204.filterlab.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sit.int204.filterlab.dto.ProductFilterCriteria;
import sit.int204.filterlab.dto.ProductResponse;
import sit.int204.filterlab.entity.Product;
import sit.int204.filterlab.repository.ProductRepository;

import java.util.List;

import static sit.int204.filterlab.specification.ProductSpecifications.*;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // ===== Ex 9 =====
    // Compose ALL blocks from ProductSpecifications using the fields of ProductFilterCriteria.
    // Check your work: run ProductServiceTest.
    public Page<ProductResponse> searchProducts(ProductFilterCriteria c, Pageable pageable) {
        Specification<Product> spec = Specification.where(hasNameLike(c.getKeyword()));
        // TODO Ex9: .and(hasBrand(...)).and(...) ... for every field in ProductFilterCriteria

        return productRepository.findAll(spec, pageable).map(ProductResponse::from);
    }

    // Uses Ex10
    public List<ProductResponse> findPremiumAvailable() {
        return productRepository.findAll(premiumAvailable())
                .stream().map(ProductResponse::from).toList();
    }
}
