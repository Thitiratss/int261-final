package sit.int204.authlab.dto;

import sit.int204.authlab.entity.SalesOrder;

public record OrderResponse(Integer orderNumber, String status, Integer customerNumber, String customerName) {
    public static OrderResponse from(SalesOrder o) {
        return new OrderResponse(o.getOrderNumber(), o.getStatus(),
                o.getCustomer().getCustomerNumber(), o.getCustomer().getName());
    }
}
