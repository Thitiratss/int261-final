package sit.int204.authlab.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "customers")
public class Customer {
    @Id
    private Integer customerNumber;
    private String name;
    @Column(precision = 12, scale = 2)
    private BigDecimal creditLimit;
    private String salesRep;            // username of the assigned sales rep

    public Integer getCustomerNumber() { return customerNumber; }
    public void setCustomerNumber(Integer customerNumber) { this.customerNumber = customerNumber; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getCreditLimit() { return creditLimit; }
    public void setCreditLimit(BigDecimal creditLimit) { this.creditLimit = creditLimit; }
    public String getSalesRep() { return salesRep; }
    public void setSalesRep(String salesRep) { this.salesRep = salesRep; }
}
