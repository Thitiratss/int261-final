package sit.int204.authlab;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Part B: HTTP authorization (B2), object-level (B4), business rules (B5). */
class AuthorizationTest extends ApiTestSupport {

    // ---------- B2 ----------
    @Test @DisplayName("B2 no token -> 401")
    void b2_noToken() throws Exception {
        mvc.perform(get("/api/products")).andExpect(status().isUnauthorized());
    }

    @Test @DisplayName("B2 refresh token used as Bearer -> 401")
    void b2_refreshAsBearer() throws Exception {
        mvc.perform(get("/api/products").header(HttpHeaders.AUTHORIZATION, "Bearer " + refreshToken("sales-a")))
                .andExpect(status().isUnauthorized());
    }

    @Test @DisplayName("B2 product:read -> sales-a 200, admin 403")
    void b2_products() throws Exception {
        mvc.perform(get("/api/products").header(HttpHeaders.AUTHORIZATION, bearer("sales-a")))
                .andExpect(status().isOk());
        mvc.perform(get("/api/products").header(HttpHeaders.AUTHORIZATION, bearer("admin")))
                .andExpect(status().isForbidden());
    }

    @Test @DisplayName("B2 user:manage -> admin 200, finance 403")
    void b2_admin() throws Exception {
        mvc.perform(get("/api/admin/users").header(HttpHeaders.AUTHORIZATION, bearer("admin")))
                .andExpect(status().isOk());
        mvc.perform(get("/api/admin/users").header(HttpHeaders.AUTHORIZATION, bearer("finance-f")))
                .andExpect(status().isForbidden());
    }

    @Test @DisplayName("B2 order:read -> finance 403")
    void b2_financeCannotReadOrders() throws Exception {
        mvc.perform(get("/api/orders/5001").header(HttpHeaders.AUTHORIZATION, bearer("finance-f")))
                .andExpect(status().isForbidden());
    }

    @Test @DisplayName("B2 deny by default: unmapped path -> 403 even with a valid token")
    void b2_denyByDefault() throws Exception {
        mvc.perform(get("/api/secret").header(HttpHeaders.AUTHORIZATION, bearer("sales-a")))
                .andExpect(status().isForbidden());
    }

    // ---------- B4 ----------
    @Test @DisplayName("B4 sales-a reads own customer's order 5001 -> 200")
    void b4_ownOrder() throws Exception {
        mvc.perform(get("/api/orders/5001").header(HttpHeaders.AUTHORIZATION, bearer("sales-a")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderNumber").value(5001));
    }

    @Test @DisplayName("B4 sales-a reads sales-b's order 5002 -> 403 (same role, other data scope)")
    void b4_otherRepsOrder() throws Exception {
        mvc.perform(get("/api/orders/5002").header(HttpHeaders.AUTHORIZATION, bearer("sales-a")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/orders/5002").header(HttpHeaders.AUTHORIZATION, bearer("sales-b")))
                .andExpect(status().isOk());
    }

    @Test @DisplayName("B4 sales-a cannot cancel sales-b's order 5002 -> 403")
    void b4_cancelOtherRepsOrder() throws Exception {
        mvc.perform(post("/api/orders/5002/cancel").header(HttpHeaders.AUTHORIZATION, bearer("sales-a")))
                .andExpect(status().isForbidden());
    }

    // ---------- B5 ----------
    @Test @DisplayName("B5 cancel Shipped order 5003 -> 409")
    void b5_cancelShipped() throws Exception {
        mvc.perform(post("/api/orders/5003/cancel").header(HttpHeaders.AUTHORIZATION, bearer("sales-a")))
                .andExpect(status().isConflict());
    }

    @Test @DisplayName("B5 cancel In Process order 5004 -> 200 Cancelled")
    void b5_cancelOk() throws Exception {
        mvc.perform(post("/api/orders/5004/cancel").header(HttpHeaders.AUTHORIZATION, bearer("sales-a")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("Cancelled"));
    }

    @Test @DisplayName("B5 credit limit: finance 200, negative 400, sales-a 403")
    void b5_creditLimit() throws Exception {
        mvc.perform(patch("/api/customers/9001/credit-limit").header(HttpHeaders.AUTHORIZATION, bearer("finance-f"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"creditLimit\":50000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.creditLimit").value(50000));
        mvc.perform(patch("/api/customers/9001/credit-limit").header(HttpHeaders.AUTHORIZATION, bearer("finance-f"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"creditLimit\":-1}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/api/customers/9001/credit-limit").header(HttpHeaders.AUTHORIZATION, bearer("sales-a"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"creditLimit\":99999}"))
                .andExpect(status().isForbidden());
    }
}
