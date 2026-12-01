package sit.int204.authlab.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sit.int204.authlab.entity.SalesOrder;

public interface OrderRepository extends JpaRepository<SalesOrder, Integer> {
}
