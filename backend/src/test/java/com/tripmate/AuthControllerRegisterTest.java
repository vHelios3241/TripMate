package com.tripmate;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import com.tripmate.entity.User;
import com.tripmate.mapper.UserMapper;
import com.tripmate.user.dto.RegisterRequest;

import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthControllerRegisterTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserMapper userMapper;

    private MockMvc mockMvc;
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private static final String TEST_USER = "test_reg_user";
    private static final String TEST_PASS = "passw0rd123";

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        userMapper.delete(null);
    }

    @Test
    @Order(1)
    void normalRegister_shouldSuccess() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername(TEST_USER);
        req.setPassword(TEST_PASS);

        String body = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.message", is("success")))
                .andExpect(jsonPath("$.data", notNullValue()))
                .andExpect(jsonPath("$.data.username", is(TEST_USER)))
                .andExpect(jsonPath("$.data.id", notNullValue()))
                .andReturn().getResponse().getContentAsString();

        assertFalse(body.toLowerCase().contains("token"), "响应中不应返回 JWT token 字段");
        assertFalse(body.toLowerCase().contains("jwt"), "响应中不应返回 jwt 相关字段");
        assertFalse(body.contains(TEST_PASS), "响应中不应包含明文密码");
    }

    @Test
    @Order(2)
    void duplicateUsername_shouldReturn409() throws Exception {
        registerOnce(TEST_USER, TEST_PASS);

        RegisterRequest req = new RegisterRequest();
        req.setUsername(TEST_USER);
        req.setPassword("anotherP123");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code", is(409)))
                .andExpect(jsonPath("$.message", is("用户名已存在")));
    }

    @Test
    @Order(3)
    void invalidUsernameTooShort_shouldFail() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("ab");
        req.setPassword(TEST_PASS);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is(400)));
    }

    @Test
    @Order(4)
    void invalidUsernameSpecialChars_shouldFail() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("bad!user");
        req.setPassword(TEST_PASS);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is(400)));
    }

    @Test
    @Order(5)
    void invalidPasswordTooShort_shouldFail() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("valid_user");
        req.setPassword("ab1");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is(400)));
    }

    @Test
    @Order(6)
    void invalidPasswordNoNumber_shouldFail() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("valid_user2");
        req.setPassword("lettersOnly");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is(400)));
    }

    @Test
    @Order(7)
    void invalidPasswordNoLetter_shouldFail() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("valid_user3");
        req.setPassword("12345678");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code", is(400)));
    }

    @Test
    @Order(8)
    void passwordStoredAsBCryptHash_notPlaintext() throws Exception {
        registerOnce("bcrypt_check_user", "SecureP999");

        User saved = userMapper.selectOne(null);
        assertNotNull(saved);

        assertTrue(saved.getPassword().startsWith("$2a$")
                        || saved.getPassword().startsWith("$2b$"),
                "数据库中的密码应是 BCrypt 哈希，实际值: " + saved.getPassword());

        assertNotEquals("SecureP999", saved.getPassword(),
                "数据库中不应存储明文密码");

        assertTrue(ENCODER.matches("SecureP999", saved.getPassword()),
                "BCrypt 哈希应能被正确验证");
    }

    @Test
    @Order(9)
    void registerResponseNoJwt_noTokenField() throws Exception {
        String body = registerOnce("no_jwt_user", "GoodP234");

        assertFalse(body.toLowerCase().contains("\"token\""), "响应不应包含 token 字段");
        assertFalse(body.toLowerCase().contains("\"jwt\""), "响应不应包含 jwt 字段");
        assertFalse(body.toLowerCase().contains("\"authorization\""), "响应不应包含 authorization 字段");
    }

    private String registerOnce(String username, String password) throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setUsername(username);
        req.setPassword(password);

        return mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andReturn().getResponse().getContentAsString();
    }
}