package sit.int204.filterlab.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sit.int204.filterlab.entity.Brand;

public interface BrandRepository extends JpaRepository<Brand, Long> {
}
