package sit.int204.filterlab.dto;

import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Filter DTO: Spring binds query-string parameters into this object (@ModelAttribute).
 * e.g. /api/v1/products?keyword=pro&minPrice=30000&inStock=true
 * Every field is OPTIONAL (may be null).
 */
public class ProductFilterCriteria {
    private String keyword;          // matches name OR sku
    private Long brandId;
    private String category;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String status;
    private Boolean inStock;         // true = only stockQuantity > 0
    private String country;          // brand.countryOfOrigin (JOIN)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate releasedFrom;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate releasedTo;
    private List<String> categories; // ?categories=FLAGSHIP&categories=FOLDABLE

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public Long getBrandId() { return brandId; }
    public void setBrandId(Long brandId) { this.brandId = brandId; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }
    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getInStock() { return inStock; }
    public void setInStock(Boolean inStock) { this.inStock = inStock; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public LocalDate getReleasedFrom() { return releasedFrom; }
    public void setReleasedFrom(LocalDate releasedFrom) { this.releasedFrom = releasedFrom; }
    public LocalDate getReleasedTo() { return releasedTo; }
    public void setReleasedTo(LocalDate releasedTo) { this.releasedTo = releasedTo; }
    public List<String> getCategories() { return categories; }
    public void setCategories(List<String> categories) { this.categories = categories; }
}
