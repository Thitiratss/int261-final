package sit.int261.classicmodelapi.products;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import sit.int261.classicmodelapi.Product;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    public Page<Product> findAll(ProductQueryDto filters, Pageable pageable) {
        Specification<Product> spec = ProductSpecifications.createSpecFrom(filters);
        return productRepository.findAll(spec, pageable);
    }
}
