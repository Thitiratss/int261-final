package sit.int204.authlab.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import sit.int204.authlab.dto.OrderResponse;
import sit.int204.authlab.entity.SalesOrder;
import sit.int204.authlab.repository.OrderRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // ===== B3 + B4 =====
    @PreAuthorize("hasAuthority('order:read')")
    @Transactional(readOnly = true)
    public OrderResponse getOrder(int orderNumber) {
        SalesOrder order = findOrThrow(orderNumber);
        checkCustomerScope(order);
        return OrderResponse.from(order);
    }

    // ===== B3 + B4 + B5 =====
    @PreAuthorize("hasAuthority('order:cancel')")
    @Transactional
    public OrderResponse cancelOrder(int orderNumber) {
        SalesOrder order = findOrThrow(orderNumber);
        checkCustomerScope(order);                                   // object-level
        if (!"In Process".equals(order.getStatus())) {               // business validation
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Only 'In Process' orders can be cancelled (current: " + order.getStatus() + ")");
        }
        order.setStatus("Cancelled");
        return OrderResponse.from(orderRepository.save(order));
    }

    private SalesOrder findOrThrow(int orderNumber) {
        return orderRepository.findById(orderNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    // ===== B4 : data scope. Same role, different customers =====
    private void checkCustomerScope(SalesOrder order) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUser = auth.getName();                          // "sub" claim from the JWT
        if (!currentUser.equals(order.getCustomer().getSalesRep())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Order " + order.getOrderNumber() + " is outside your customer scope");
        }
    }
}
