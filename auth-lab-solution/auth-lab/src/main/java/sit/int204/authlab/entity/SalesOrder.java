package sit.int204.authlab.entity;

import jakarta.persistence.*;

// Named SalesOrder because ORDER is a reserved word in SQL/JPQL
@Entity
@Table(name = "orders")
public class SalesOrder {
    @Id
    private Integer orderNumber;

    private String status;              // "In Process", "Shipped", "Cancelled"

    @ManyToOne
    @JoinColumn(name = "customer_number")
    private Customer customer;

    public Integer getOrderNumber() { return orderNumber; }
    public void setOrderNumber(Integer orderNumber) { this.orderNumber = orderNumber; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
}
