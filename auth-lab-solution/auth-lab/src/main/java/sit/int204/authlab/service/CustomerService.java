package sit.int204.authlab.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import sit.int204.authlab.dto.CustomerResponse;
import sit.int204.authlab.entity.Customer;
import sit.int204.authlab.repository.CustomerRepository;

import java.math.BigDecimal;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // ===== B3 + B5 =====
    @PreAuthorize("hasAuthority('customer:credit:update')")
    @Transactional
    public CustomerResponse updateCreditLimit(int customerNumber, BigDecimal newLimit) {
        if (newLimit == null || newLimit.signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "creditLimit must be >= 0");
        }
        Customer c = customerRepository.findById(customerNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
        c.setCreditLimit(newLimit);
        return CustomerResponse.from(customerRepository.save(c));
    }
}
