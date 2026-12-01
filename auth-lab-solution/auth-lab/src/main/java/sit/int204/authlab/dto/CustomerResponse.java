package sit.int204.authlab.dto;

import sit.int204.authlab.entity.Customer;

import java.math.BigDecimal;

public record CustomerResponse(Integer customerNumber, String name, BigDecimal creditLimit, String salesRep) {
    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(c.getCustomerNumber(), c.getName(), c.getCreditLimit(), c.getSalesRep());
    }
}
