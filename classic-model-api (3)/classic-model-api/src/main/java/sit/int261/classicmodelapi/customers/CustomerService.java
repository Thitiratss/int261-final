package sit.int261.classicmodelapi.customers;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import sit.int261.classicmodelapi.Customer;

import static sit.int261.classicmodelapi.customers.CustomerSpecifications.*;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public Page<Customer> searchCustomers(
            CustomerQueryDto c,
            Pageable pageable) {

        Specification<Customer> spec =
                Specification.<Customer>where(hasKeyword(c.getKeyword()))
                        .and(hasCity(c.getCity()))
                        .and(hasState(c.getState()))
                        .and(hasCountry(c.getCountry()))
                        .and(creditLimitBetween(
                                c.getMinCreditLimit(),
                                c.getMaxCreditLimit()
                        ));

        // มี Credit Limit หรือไม่
        if (c.getHasCreditLimit() != null) {

            if (c.getHasCreditLimit()) {
                spec = spec.and(hasCreditLimit());
            } else {
                spec = spec.and(hasNoCreditLimit());
            }
        }

        return customerRepository.findAll(spec, pageable);
    }
}