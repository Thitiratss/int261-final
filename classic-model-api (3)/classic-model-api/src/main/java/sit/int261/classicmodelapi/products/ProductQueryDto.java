
package sit.int261.classicmodelapi.products;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
public class ProductQueryDto {

    // ค้นหาจากชื่อสินค้า หรือชื่อผู้ขาย
    private String keyword;

    // กรองตาม Product Line
    private String productLine;

    // กรองตาม Category (ต้องมี field หรือ relationship ในฐานข้อมูลก่อน)
    private String category;

    // ราคาต่ำสุด
    private BigDecimal minPrice;

    // ราคาสูงสุด
    private BigDecimal maxPrice;

    // จำนวนสินค้าในคลังขั้นต่ำ
    private Integer minStock;
}


//@NotBlank(message = "Product name is required")
//private String productName;
//
//@NotBlank(message = "Product vendor is required")
//private String productVendor;
//
//@NotNull(message = "Buy price is required")
//@PositiveOrZero(message = "Buy price must be zero or greater")
//private BigDecimal buyPrice;
//
//@NotNull(message = "MSRP is required")
//@Positive(message = "MSRP must be greater than zero")
//private BigDecimal msrp;
//
//@NotNull(message = "Quantity is required")
//@PositiveOrZero(message = "Quantity must be zero or greater")
//private Short quantityInStock;

//
//ตัวอย่างใน DTO:
//@Getter
//@Setter
//public class ProductQueryDto {
//
//    private String keyword;
//
//    @DecimalMin(value = "0.0", message = "Min price must be zero or greater")
//    private BigDecimal minPrice;
//
//    @DecimalMin(value = "0.0", message = "Max price must be zero or greater")
//    private BigDecimal maxPrice;
//
//    @Min(value = 0, message = "Min stock must be zero or greater")
//    private Integer minStock;
//
//    private String productLine;
//}
//
//
//หมายเหตุ: @DecimalMin และ @Min ไม่ได้บังคับว่าต้องมีค่า ถ้าเป็น null จะผ่านได้ ถ้าต้องการบังคับให้มีค่าด้วย ให้เพิ่ม @NotNull