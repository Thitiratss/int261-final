package sit.int261.finalexam.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ProductRequest {
    @NotBlank(message = "productCode is required")
    @Size(min = 2, max = 15, message = "productCode must be 2-15 chars")
    @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "productCode must be alphanumeric")
    private String productCode;

    @NotBlank(message = "productName is required")
    @Size(min = 2, max = 70, message = "productName must be 2-70 chars")
    private String productName;

    @NotBlank(message = "productLine is required")
    private String productLine;

    @Size(max = 10)
    private String productScale;

    @Size(max = 50)
    private String productVendor;

    private String productDescription;

    @NotNull(message = "quantityInStock is required")
    @Min(value = 0, message = "quantityInStock must be >= 0")
    @Max(value = 100000, message = "quantityInStock is too large")
    private Integer quantityInStock;

    @NotNull(message = "buyPrice is required")
    @PositiveOrZero(message = "buyPrice must be >= 0")
    @Digits(integer = 8, fraction = 2, message = "buyPrice format invalid")
    private BigDecimal buyPrice;

    @Positive(message = "msrp must be > 0")
    private BigDecimal msrp;

    private Boolean active = true;

    @PastOrPresent(message = "releaseDate cannot be in the future")
    private LocalDate releaseDate;
}
