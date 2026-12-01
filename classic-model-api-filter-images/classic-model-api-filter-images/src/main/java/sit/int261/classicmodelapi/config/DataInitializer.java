package sit.int261.classicmodelapi.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import sit.int261.classicmodelapi.entity.Product;
import sit.int261.classicmodelapi.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (productRepository.count() == 0) {
            Product p1 = new Product();
            p1.setProductCode("S12_1099");
            p1.setProductName("1968 Ford Mustang");
            p1.setProductScale("1:12");
            p1.setProductVendor("Autoart Studio Design");
            p1.setProductDescription("Hood, doors and trunk all open.");
            p1.setQuantityInStock((short) 68);
            p1.setBuyPrice(new BigDecimal("95.34"));
            p1.setMsrp(new BigDecimal("194.57"));

            Product p2 = new Product();
            p2.setProductCode("S18_3029");
            p2.setProductName("1999 Yamaha Speed Boat");
            p2.setProductScale("1:18");
            p2.setProductVendor("Min Lin Diecast");
            p2.setProductDescription("Exact replica of the 1999 Yamaha Speed Boat.");
            p2.setQuantityInStock((short) 425);
            p2.setBuyPrice(new BigDecimal("51.61"));
            p2.setMsrp(new BigDecimal("86.02"));

            productRepository.saveAll(List.of(p1, p2));
        }
    }
}
