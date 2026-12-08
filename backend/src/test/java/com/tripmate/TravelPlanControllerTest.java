package com.tripmate;

import com.tripmate.auth.JwtService;
import com.tripmate.entity.TravelPlan;
import com.tripmate.entity.User;
import com.tripmate.mapper.TravelPlanMapper;
import com.tripmate.mapper.UserMapper;
import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 旅行计划接口测试
 *
 * <p>重点验证三件事：未认证必须 401；计划归属一律取登录用户而非请求体；
 * 访问他人的计划必须返回 404 而不是把数据吐出来。</p>
 */
@SpringBootTest
@ActiveProfiles("test")
class TravelPlanControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    @Qualifier("springSecurityFilterChain")
    private Filter springSecurityFilterChain;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TravelPlanMapper travelPlanMapper;

    @Autowired
    private JwtService jwtService;

    private MockMvc mockMvc;

    private User userA;
    private User userB;
    private String tokenA;
    private String tokenB;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext)
                .addFilters(springSecurityFilterChain)
                .build();

        travelPlanMapper.delete(null);
        userMapper.delete(null);

        userA = insertUser("travel_user_a");
        userB = insertUser("travel_user_b");
        tokenA = jwtService.generateToken(userA.getId());
        tokenB = jwtService.generateToken(userB.getId());
    }

    @Test
    void list_withoutToken_shouldReturn401() throws Exception {
        mockMvc.perform(get("/api/travel-plans"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code", is(401)));
    }

    @Test
    void create_withoutToken_shouldReturn401() throws Exception {
        mockMvc.perform(post("/api/travel-plans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody("未认证计划")))
                .andExpect(status().isUnauthorized());
    }

    /**
     * 请求体里故意塞入 userB 的 userId，服务端必须忽略，归属仍为当前登录用户。
     */
    @Test
    void create_shouldIgnoreUserIdFromRequestBody() throws Exception {
        String body = """
                {"title":"杭州三日","city":"杭州","startDate":"2026-05-01","endDate":"2026-05-03",
                 "totalBudget":1500.00,"userId":%d}
                """.formatted(userB.getId());

        mockMvc.perform(post("/api/travel-plans")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.data.title", is("杭州三日")))
                .andExpect(jsonPath("$.data.id").exists());

        List<TravelPlan> saved = travelPlanMapper.selectList(null);
        assertEquals(1, saved.size());
        assertEquals(userA.getId(), saved.get(0).getUserId(), "计划归属必须是当前登录用户，而不是请求体里的 userId");
    }

    @Test
    void list_shouldOnlyContainOwnPlans() throws Exception {
        createPlan(tokenA, "A的计划");
        createPlan(tokenB, "B的计划");

        mockMvc.perform(get("/api/travel-plans")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].title", is("A的计划")));
    }

    @Test
    void detail_ownPlan_shouldReturn200() throws Exception {
        long planId = createPlan(tokenA, "A的计划");

        mockMvc.perform(get("/api/travel-plans/" + planId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id", is((int) planId)))
                .andExpect(jsonPath("$.data.title", is("A的计划")));
    }

    /**
     * 横向越权核心用例：B 拿着自己的合法令牌访问 A 的计划，必须 404 且不返回任何计划内容。
     */
    @Test
    void detail_otherUsersPlan_shouldReturn404() throws Exception {
        long planId = createPlan(tokenA, "A的私密计划");

        mockMvc.perform(get("/api/travel-plans/" + planId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is(404)))
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void detail_notExist_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/travel-plans/999999")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code", is(404)));
    }

    @Test
    void create_blankTitle_shouldReturn400() throws Exception {
        String body = """
                {"title":"","city":"杭州","startDate":"2026-05-01","endDate":"2026-05-03","totalBudget":1500.00}
                """;

        mockMvc.perform(post("/api/travel-plans")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is(400)));
    }

    @Test
    void create_endDateBeforeStartDate_shouldReturn400() throws Exception {
        String body = """
                {"title":"倒序日期","city":"杭州","startDate":"2026-05-05","endDate":"2026-05-01","totalBudget":1500.00}
                """;

        mockMvc.perform(post("/api/travel-plans")
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is(400)));
    }

    private String validBody(String title) {
        return """
                {"title":"%s","city":"杭州","startDate":"2026-05-01","endDate":"2026-05-03","totalBudget":1500.00}
                """.formatted(title);
    }

    private long createPlan(String token, String title) throws Exception {
        String response = mockMvc.perform(post("/api/travel-plans")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody(title)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(response).path("data").path("id").asLong();
    }

    private User insertUser(String username) {
        User user = new User();
        user.setUsername(username);
        user.setPassword("$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy");
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);
        return user;
    }
}
