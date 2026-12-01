package sit.int261.finalexam.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sit.int261.finalexam.entity.ProductLine;

public interface ProductLineRepository extends JpaRepository<ProductLine, String> {
}
