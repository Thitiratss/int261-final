package sit.int204.authlab;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import sit.int204.authlab.service.CustomerService;
import sit.int204.authlab.service.OrderService;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * B3: call services DIRECTLY (no HTTP, no URL rules).
 * Only @PreAuthorize + @EnableMethodSecurity can stop these calls.
 */
class MethodSecurityTest extends ApiTestSupport {   // same Spring context as the other tests

    @Autowired OrderService orderService;
    @Autowired CustomerService customerService;

    @Test @WithMockUser(username = "sales-a", authorities = "product:read")
    @DisplayName("B3 getOrder without order:read -> AccessDeniedException")
    void b3_getOrderDenied() {
        assertThatThrownBy(() -> orderService.getOrder(5001)).isInstanceOf(AccessDeniedException.class);
    }

    @Test @WithMockUser(username = "sales-a", authorities = "order:read")
    @DisplayName("B3 cancelOrder without order:cancel -> AccessDeniedException")
    void b3_cancelDenied() {
        assertThatThrownBy(() -> orderService.cancelOrder(5001)).isInstanceOf(AccessDeniedException.class);
    }

    @Test @WithMockUser(username = "sales-a", authorities = "customer:read")
    @DisplayName("B3 updateCreditLimit without customer:credit:update -> AccessDeniedException")
    void b3_creditDenied() {
        assertThatThrownBy(() -> customerService.updateCreditLimit(9002, new BigDecimal("1")))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test @WithMockUser(username = "sales-a", authorities = "order:read")
    @DisplayName("B3 getOrder with order:read on own order -> OK")
    void b3_getOrderAllowed() {
        assertThat(orderService.getOrder(5001).orderNumber()).isEqualTo(5001);
    }
}
