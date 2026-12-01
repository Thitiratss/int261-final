package sit.int261.finalexam.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import sit.int261.finalexam.entity.Product;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, String>, JpaSpecificationExecutor<Product> {
    // Endpoint ดึงลูกตาม Parent (ProductLine) ทั้งแบบ List และแบบ Pageable
    List<Product> findByProductLine_ProductLineIgnoreCase(String productLine);
    Page<Product> findByProductLine_ProductLineIgnoreCase(String productLine, Pageable pageable);
}
