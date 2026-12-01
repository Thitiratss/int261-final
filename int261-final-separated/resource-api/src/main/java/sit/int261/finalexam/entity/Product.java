package sit.int261.finalexam.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "products")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Product {
    @Id
    @Column(name = "productCode", length = 15)
    private String productCode;

    @Column(name = "productName", nullable = false, length = 70)
    private String productName;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "productLine")
    private ProductLine productLine;

    @Column(name = "productScale", length = 10)
    private String productScale;

    @Column(name = "productVendor", length = 50)
    private String productVendor;

    @Column(name = "productDescription", columnDefinition = "TEXT")
    private String productDescription;

    @Column(name = "quantityInStock")
    private Integer quantityInStock;

    @Column(name = "buyPrice", precision = 10, scale = 2)
    private BigDecimal buyPrice;

    @Column(name = "MSRP", precision = 10, scale = 2)
    private BigDecimal msrp;

    @Column(name = "active")
    @Builder.Default
    private Boolean active = true;

    @Column(name = "releaseDate")
    private LocalDate releaseDate;
}
