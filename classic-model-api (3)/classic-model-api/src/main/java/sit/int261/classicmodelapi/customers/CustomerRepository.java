
package sit.int261.classicmodelapi.customers;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import sit.int261.classicmodelapi.Customer;

public interface CustomerRepository extends
        JpaRepository<Customer, Integer>,
        JpaSpecificationExecutor<Customer> {
}
