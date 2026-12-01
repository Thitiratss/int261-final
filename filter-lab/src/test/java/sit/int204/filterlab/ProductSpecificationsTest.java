package sit.int204.filterlab;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import sit.int204.filterlab.entity.Product;
import sit.int204.filterlab.repository.ProductRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static sit.int204.filterlab.specification.ProductSpecifications.*;

/**
 * Run this class (green ▶ next to the class name) to check Exercises 0-8 and 10.
 * Seed data: src/main/resources/data.sql (15 products, 5 brands).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@TestMethodOrder(MethodOrderer.MethodName.class)
class ProductSpecificationsTest {

    @Autowired
    ProductRepository repo;

    private List<String> names(List<Product> list) {
        return list.stream().map(Product::getName).toList();
    }

    // ---------- Ex 0 (worked example) ----------
    @Test @DisplayName("Ex0 hasCategory: FOLDABLE -> 3 products")
    void ex00_hasCategory() {
        assertThat(repo.count(hasCategory("FOLDABLE"))).isEqualTo(3);
    }

    @Test @DisplayName("Ex0 hasCategory: null/blank -> ignored (15)")
    void ex00_hasCategory_null() {
        assertThat(repo.count(hasCategory(null))).isEqualTo(15);
        assertThat(repo.count(hasCategory("  "))).isEqualTo(15);
    }

    // ---------- Ex 1 ----------
    @Test @DisplayName("Ex1 hasStatus: OUT_OF_STOCK -> 3, null -> 15")
    void ex01_hasStatus() {
        assertThat(repo.count(hasStatus("OUT_OF_STOCK"))).isEqualTo(3);
        assertThat(repo.count(hasStatus(null))).isEqualTo(15);
    }

    // ---------- Ex 2 ----------
    @Test @DisplayName("Ex2 hasNameLike: 'pro' (any case) -> 3")
    void ex02_hasNameLike_name() {
        assertThat(repo.count(hasNameLike("pro"))).isEqualTo(3);
        assertThat(repo.count(hasNameLike("  PRO "))).isEqualTo(3);
    }

    @Test @DisplayName("Ex2 hasNameLike: also matches SKU, 'sam' -> 4")
    void ex02_hasNameLike_sku() {
        assertThat(repo.count(hasNameLike("sam"))).isEqualTo(4);
    }

    @Test @DisplayName("Ex2 hasNameLike: blank -> 15")
    void ex02_hasNameLike_blank() {
        assertThat(repo.count(hasNameLike(""))).isEqualTo(15);
    }

    // ---------- Ex 3 ----------
    @Test @DisplayName("Ex3 hasBrand: brandId 2 (Samsung) -> 4, null -> 15")
    void ex03_hasBrand() {
        assertThat(repo.count(hasBrand(2L))).isEqualTo(4);
        assertThat(repo.count(hasBrand(null))).isEqualTo(15);
    }

    // ---------- Ex 4 ----------
    @Test @DisplayName("Ex4 priceBetween: 30000..45000 -> 5")
    void ex04_price_both() {
        assertThat(repo.count(priceBetween(new BigDecimal("30000"), new BigDecimal("45000")))).isEqualTo(5);
    }

    @Test @DisplayName("Ex4 priceBetween: only max 10000 -> 2")
    void ex04_price_maxOnly() {
        assertThat(repo.count(priceBetween(null, new BigDecimal("10000")))).isEqualTo(2);
    }

    @Test @DisplayName("Ex4 priceBetween: only min 50000 -> 2")
    void ex04_price_minOnly() {
        assertThat(repo.count(priceBetween(new BigDecimal("50000"), null))).isEqualTo(2);
    }

    @Test @DisplayName("Ex4 priceBetween: both null -> 15")
    void ex04_price_none() {
        assertThat(repo.count(priceBetween(null, null))).isEqualTo(15);
    }

    // ---------- Ex 5 ----------
    @Test @DisplayName("Ex5 inStockOnly: true -> 11, false/null -> 15")
    void ex05_inStock() {
        assertThat(repo.count(inStockOnly(true))).isEqualTo(11);
        assertThat(repo.count(inStockOnly(false))).isEqualTo(15);
        assertThat(repo.count(inStockOnly(null))).isEqualTo(15);
    }

    // ---------- Ex 6 ----------
    @Test @DisplayName("Ex6 releasedBetween: year 2025 -> 10")
    void ex06_released() {
        assertThat(repo.count(releasedBetween(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31))))
                .isEqualTo(10);
    }

    @Test @DisplayName("Ex6 releasedBetween: before 2024-12-31 -> 5")
    void ex06_released_toOnly() {
        assertThat(repo.count(releasedBetween(null, LocalDate.of(2024, 12, 31)))).isEqualTo(5);
    }

    // ---------- Ex 7 ----------
    @Test @DisplayName("Ex7 categoryIn: [FLAGSHIP, FOLDABLE] -> 9, empty -> 15")
    void ex07_categoryIn() {
        assertThat(repo.count(categoryIn(List.of("FLAGSHIP", "FOLDABLE")))).isEqualTo(9);
        assertThat(repo.count(categoryIn(List.of()))).isEqualTo(15);
        assertThat(repo.count(categoryIn(null))).isEqualTo(15);
    }

    // ---------- Ex 8 ----------
    @Test @DisplayName("Ex8 hasBrandCountry (JOIN): 'usa' -> 6, 'Japan' -> 2")
    void ex08_country() {
        assertThat(repo.count(hasBrandCountry("usa"))).isEqualTo(6);
        assertThat(repo.count(hasBrandCountry(" Japan "))).isEqualTo(2);
        assertThat(repo.count(hasBrandCountry(null))).isEqualTo(15);
    }

    // ---------- Ex 10 ----------
    @Test @DisplayName("Ex10 premiumAvailable: (price>=40000 OR FOLDABLE) AND NOT OUT_OF_STOCK -> 5")
    void ex10_premium() {
        List<Product> result = repo.findAll(premiumAvailable());
        assertThat(names(result)).containsExactlyInAnyOrder(
                "iPhone 16 Pro", "Galaxy S25 Ultra", "Galaxy Z Fold7",
                "Xperia 1 VII", "Pixel 10 Pro Fold");
    }
}
