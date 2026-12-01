package sit.int261.classicmodelapi.customers;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CustomerQueryDto {

    private String keyword;
    private String city;
    private String state;
    private String country;

    private BigDecimal minCreditLimit;
    private BigDecimal maxCreditLimit;

    private Boolean hasCreditLimit;
}