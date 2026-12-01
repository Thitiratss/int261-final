package sit.int261.finalexam.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import sit.int261.finalexam.entity.AppUser;
import sit.int261.finalexam.entity.Product;
import sit.int261.finalexam.entity.ProductLine;
import sit.int261.finalexam.repository.AppUserRepository;
import sit.int261.finalexam.repository.ProductLineRepository;
import sit.int261.finalexam.repository.ProductRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final ProductLineRepository productLineRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.saveAll(List.of(
                    AppUser.builder().username("admin").password(passwordEncoder.encode("12345678"))
                            .roles("ROLE_ADMIN,product:read,product:write").build(),
                    AppUser.builder().username("sales").password(passwordEncoder.encode("12345678"))
                            .roles("ROLE_SALES_REP,product:read").build(),
                    AppUser.builder().username("guest").password(passwordEncoder.encode("12345678"))
                            .roles("ROLE_GUEST").build()
            ));
        }

        if (productLineRepository.count() == 0) {
            ProductLine classicCars = productLineRepository.save(ProductLine.builder()
                    .productLine("Classic Cars")
                    .textDescription("Attention car enthusiasts: Make your wildest car ownership dreams come true.")
                    .imageUrl("https://example.com/images/classic-cars.png")
                    .build());

            ProductLine motorcycles = productLineRepository.save(ProductLine.builder()
                    .productLine("Motorcycles")
                    .textDescription("Our motorcycles are state of the art replicas of classic as well as contemporary motorcycle legends.")
                    .imageUrl("https://example.com/images/motorcycles.png")
                    .build());

            ProductLine ships = productLineRepository.save(ProductLine.builder()
                    .productLine("Ships")
                    .textDescription("The perfect holiday gift for the nautical enthusiast.")
                    .imageUrl(null)
                    .build());

            productRepository.saveAll(List.of(
                    Product.builder().productCode("S10_1949").productName("1952 Alpine Renault 1300")
                            .productLine(classicCars).productScale("1:10").productVendor("Classic Metal Creations")
                            .productDescription("Turnable front wheels; steering function; detailed interior.")
                            .quantityInStock(7305).buyPrice(new BigDecimal("98.58")).msrp(new BigDecimal("214.30"))
                            .active(true).releaseDate(LocalDate.of(2024, 5, 10)).build(),
                    Product.builder().productCode("S12_1099").productName("1968 Ford Mustang")
                            .productLine(classicCars).productScale("1:12").productVendor("Autoart Studio Design")
                            .productDescription("Hood, doors and trunk all open to reveal highly detailed interior.")
                            .quantityInStock(68).buyPrice(new BigDecimal("95.34")).msrp(new BigDecimal("194.57"))
                            .active(true).releaseDate(LocalDate.of(2024, 8, 20)).build(),
                    Product.builder().productCode("S18_2949").productName("1913 Ford Model T Speedster")
                            .productLine(classicCars).productScale("1:18").productVendor("Carousel DieCast Legends")
                            .productDescription("This 250 part reproduction includes moving handbrake and clutch.")
                            .quantityInStock(4189).buyPrice(new BigDecimal("60.78")).msrp(new BigDecimal("101.31"))
                            .active(true).releaseDate(LocalDate.of(2023, 11, 15)).build(),
                    Product.builder().productCode("S10_1678").productName("1969 Harley Davidson Ultimate Chopper")
                            .productLine(motorcycles).productScale("1:10").productVendor("Min Lin Diecast")
                            .productDescription("This replica features working kickstand, front suspension, gear-shift lever.")
                            .quantityInStock(7933).buyPrice(new BigDecimal("48.81")).msrp(new BigDecimal("95.70"))
                            .active(true).releaseDate(LocalDate.of(2025, 1, 5)).build(),
                    Product.builder().productCode("S18_3029").productName("1999 Yamaha Speed Boat")
                            .productLine(ships).productScale("1:18").productVendor("Min Lin Diecast")
                            .productDescription("Exact replica of the 1999 Yamaha Speed Boat.")
                            .quantityInStock(425).buyPrice(new BigDecimal("51.61")).msrp(new BigDecimal("86.02"))
                            .active(false).releaseDate(LocalDate.of(2022, 6, 1)).build()
            ));
        }
    }
}
