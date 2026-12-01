package sit.int204.filterlab;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import sit.int204.filterlab.dto.ProductFilterCriteria;
import sit.int204.filterlab.dto.ProductResponse;
import sit.int204.filterlab.service.ProductService;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** Exercise 9: ProductService.searchProducts must combine ALL filters. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ProductServiceTest {

    @Autowired
    ProductService service;

    private final Pageable all = PageRequest.of(0, 50);

    @Test @DisplayName("Ex9 no filters -> 15")
    void noFilter() {
        assertThat(service.searchProducts(new ProductFilterCriteria(), all).getTotalElements())
                .isEqualTo(15);
    }

    @Test @DisplayName("Ex9 FLAGSHIP + minPrice 40000 + inStock -> 3")
    void flagshipExpensiveInStock() {
        ProductFilterCriteria c = new ProductFilterCriteria();
        c.setCategory("FLAGSHIP");
        c.setMinPrice(new BigDecimal("40000"));
        c.setInStock(true);
        assertThat(service.searchProducts(c, all).getTotalElements()).isEqualTo(3);
    }

    @Test @DisplayName("Ex9 country USA + inStock + maxPrice 20000 -> 1 (Pixel 9a)")
    void usaCheapInStock() {
        ProductFilterCriteria c = new ProductFilterCriteria();
        c.setCountry("USA");
        c.setInStock(true);
        c.setMaxPrice(new BigDecimal("20000"));
        Page<ProductResponse> page = service.searchProducts(c, all);
        assertThat(page.getTotalElements()).isEqualTo(1);
        assertThat(page.getContent().get(0).name()).isEqualTo("Pixel 9a");
    }

    @Test @DisplayName("Ex9 keyword galaxy + status AVAILABLE -> 3")
    void galaxyAvailable() {
        ProductFilterCriteria c = new ProductFilterCriteria();
        c.setKeyword("galaxy");
        c.setStatus("AVAILABLE");
        assertThat(service.searchProducts(c, all).getTotalElements()).isEqualTo(3);
    }

    @Test @DisplayName("Ex9 paging + sort price desc: page size 5, first = Galaxy Z Fold7")
    void pagingAndSort() {
        Page<ProductResponse> page = service.searchProducts(new ProductFilterCriteria(),
                PageRequest.of(0, 5, Sort.by("price").descending()));
        assertThat(page.getTotalElements()).isEqualTo(15);
        assertThat(page.getTotalPages()).isEqualTo(3);
        assertThat(page.getContent()).hasSize(5);
        assertThat(page.getContent().get(0).name()).isEqualTo("Galaxy Z Fold7");
    }
}
