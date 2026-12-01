package sit.int204.filterlab.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import sit.int204.filterlab.entity.Product;

// JpaSpecificationExecutor<Product> gives us:
//   findAll(spec), findAll(spec, pageable), findAll(spec, sort), findOne(spec), count(spec) ...
public interface ProductRepository extends JpaRepository<Product, Long>,
        JpaSpecificationExecutor<Product> {
    // No custom query methods needed!
}
