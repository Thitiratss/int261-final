package sit.int261.simpleapi.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/brands")
@EnableMethodSecurity
public class BrandController {
    @PreAuthorize("hasAuthority('brand:read')")
    @GetMapping("")
    public Object getBrands() {
        return List.of("Brand1","Brand2");
     }

    @GetMapping("/{id}")
    public Object getBrands(@PathVariable String id) {
        return "Brand - " + id;
    }
}
