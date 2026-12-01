package sit.int204.authlab;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import sit.int204.authlab.security.RbacPolicy;

import static org.assertj.core.api.Assertions.assertThat;

/** B1: plain unit test, no Spring needed. */
class RbacPolicyTest {

    @Test @DisplayName("B1 SALES_REP")
    void salesRep() {
        assertThat(RbacPolicy.authoritiesFor("SALES_REP")).containsExactlyInAnyOrder(
                "ROLE_SALES_REP", "product:read", "customer:read", "order:read", "order:cancel");
    }

    @Test @DisplayName("B1 FINANCE")
    void finance() {
        assertThat(RbacPolicy.authoritiesFor("FINANCE")).containsExactlyInAnyOrder(
                "ROLE_FINANCE", "product:read", "customer:read", "payment:read", "customer:credit:update");
    }

    @Test @DisplayName("B1 ADMIN is NOT a business superuser")
    void admin() {
        assertThat(RbacPolicy.authoritiesFor("ADMIN")).containsExactlyInAnyOrder("ROLE_ADMIN", "user:manage");
    }

    @Test @DisplayName("B1 multiple roles = union of permissions")
    void union() {
        assertThat(RbacPolicy.authoritiesFor("SALES_REP,FINANCE")).contains(
                "ROLE_SALES_REP", "ROLE_FINANCE", "order:cancel", "customer:credit:update");
    }

    @Test @DisplayName("B1 GUEST / unknown / null -> no permissions")
    void nothing() {
        assertThat(RbacPolicy.authoritiesFor("GUEST")).containsExactly("ROLE_GUEST");
        assertThat(RbacPolicy.authoritiesFor(null)).isEmpty();
    }
}
