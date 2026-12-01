package sit.int204.authlab.controller;

import org.springframework.web.bind.annotation.*;
import sit.int204.authlab.dto.CreditLimitRequest;
import sit.int204.authlab.dto.CustomerResponse;
import sit.int204.authlab.dto.OrderResponse;
import sit.int204.authlab.dto.UserResponse;
import sit.int204.authlab.entity.Product;
import sit.int204.authlab.repository.CustomerRepository;
import sit.int204.authlab.repository.ProductRepository;
import sit.int204.authlab.service.CustomerService;
import sit.int204.authlab.service.OrderService;
import sit.int204.authlab.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final OrderService orderService;
    private final CustomerService customerService;
    private final UserService userService;

    public ApiController(ProductRepository productRepository, CustomerRepository customerRepository,
                         OrderService orderService, CustomerService customerService, UserService userService) {
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
        this.orderService = orderService;
        this.customerService = customerService;
        this.userService = userService;
    }

    @GetMapping("/products")
    public List<Product> products() {
        return productRepository.findAll();
    }

    @GetMapping("/customers")
    public List<CustomerResponse> customers() {
        return customerRepository.findAll().stream().map(CustomerResponse::from).toList();
    }

    @GetMapping("/orders/{id}")
    public OrderResponse order(@PathVariable int id) {
        return orderService.getOrder(id);
    }

    @PostMapping("/orders/{id}/cancel")
    public OrderResponse cancel(@PathVariable int id) {
        return orderService.cancelOrder(id);
    }

    @PatchMapping("/customers/{id}/credit-limit")
    public CustomerResponse creditLimit(@PathVariable int id, @RequestBody CreditLimitRequest req) {
        return customerService.updateCreditLimit(id, req.creditLimit());
    }

    @GetMapping("/admin/users")
    public List<UserResponse> users() {
        return userService.findAll();
    }
}
