package sit.int261.classicmodelapi.products;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RequestMapping("/api/products")
@RestController
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;
    @GetMapping
    public ResponseEntity<?> getProducts(Pageable pageable, @ModelAttribute ProductQueryDto filters) {
//        System.out.println(filters);
//        System.out.println(pageable);
        return ResponseEntity.ok().body(productService.findAll(filters, pageable));
    }
}
