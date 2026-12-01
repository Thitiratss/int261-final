package sit.int261.simpleapi.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    @GetMapping("")
    public Object getCustomers() {
        return List.of("Customer#1","Customer #2");
     }

    @GetMapping("/{id}")
    public Object getCustomer(@PathVariable String id) {
        return "Customer - " + id;
    }
}
