package sit.int204.authlab;

import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Shared helpers. Seed users: sales-a, sales-b, finance-f, admin (password = "password"). */
@SpringBootTest
@AutoConfigureMockMvc
abstract class ApiTestSupport {

    @Autowired
    protected MockMvc mvc;

    protected String loginJson(String username, String password) throws Exception {
        return mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
    }

    protected String accessToken(String username) throws Exception {
        return JsonPath.read(loginJson(username, "password"), "$.accessToken");
    }

    protected String refreshToken(String username) throws Exception {
        return JsonPath.read(loginJson(username, "password"), "$.refreshToken");
    }

    protected String bearer(String username) throws Exception {
        return "Bearer " + accessToken(username);
    }
}
