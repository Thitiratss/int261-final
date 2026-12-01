package sit.int261.classicmodelapi.customers;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import sit.int261.classicmodelapi.Customer;

@RestController
@RequestMapping("/api/v1")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // GET /api/v1/customers?keyword=Classic&country=USA
    // &minCreditLimit=10000&page=0&size=5&sort=customerName,asc

    @GetMapping("/customers")
    public ResponseEntity<?> getCustomers(
            @ModelAttribute CustomerQueryDto criteria,
            Pageable pageable) {

        return ResponseEntity.ok(
                customerService.searchCustomers(criteria, pageable)
        );
    }
}