package sit.int204.filterlab.dto;

import sit.int204.filterlab.entity.Product;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProductResponse(Long id, String sku, String name, String brand, String country,
                              String category, BigDecimal price, String status,
                              Integer stockQuantity, LocalDate releaseDate) {

    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getSku(), p.getName(),
                p.getBrand() == null ? null : p.getBrand().getName(),
                p.getBrand() == null ? null : p.getBrand().getCountryOfOrigin(),
                p.getCategory(), p.getPrice(), p.getStatus(),
                p.getStockQuantity(), p.getReleaseDate());
    }
}
