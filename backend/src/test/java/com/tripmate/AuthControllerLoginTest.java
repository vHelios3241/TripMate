package com.tripmate;

import com.tripmate.auth.JwtService;
import com.tripmate.entity.User;
import com.tripmate.mapper.UserMapper;
import com.tripmate.user.dto.LoginRequest;
import com.tripmate.user.dto.RegisterRequest;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static io.jsonwebtoken.security.Keys.hmacShaKeyFor;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthControllerLoginTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtService jwtService;

    private MockMvc mockMvc;
    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    private static final String TEST_USER = "login_test_user";
    private static final String TEST_PASS = "LoginP@ssw0rd";
    private static final String WRONG_PASS = "WrongPassword123";

    @BeforeEach
    void setup() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        userMapper.delete(null);
    }

    @Test
    @Order(1)
    void correctCredentials_loginSuccess() throws Exception {
        registerUser(TEST_USER, TEST_PASS);

        LoginRequest req = new LoginRequest();
        req.setUsername(TEST_USER);
        req.setPassword(TEST_PASS);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code", is(0)))
                .andExpect(jsonPath("$.message", is("success")))
                .andExpect(jsonPath("$.data.token", notNullValue()))
                .andExpect(jsonPath("$.data.tokenType", is("Bearer")))
                .andExpect(jsonPath("$.data.expiresIn", is(7200)))
                .andExpect(jsonPath("$.data.username", is(TEST_USER)))
                .andExpect(jsonPath("$.data.id", notNullValue()));
    }

    @Test
    @Order(2)
    void usernameNotFound_loginFailed() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setUsername("nonexistent_user");
        req.setPassword(TEST_PASS);

        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code", is(401)))
                .andExpect(jsonPath("$.message", is("用户名或密码错误")))
                .andReturn().getResponse().getContentAsString();

        assertFalse(body.contains("\"token\""));
    }

    @Test
    @Order(3)
    void wrongPassword_loginFailed() throws Exception {
        registerUser(TEST_USER, TEST_PASS);

        LoginRequest req = new LoginRequest();
        req.setUsername(TEST_USER);
        req.setPassword(WRONG_PASS);

        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code", is(401)))
                .andExpect(jsonPath("$.message", is("用户名或密码错误")))
                .andReturn().getResponse().getContentAsString();

        assertFalse(body.contains("\"token\""));
    }

    @Test
    @Order(4)
    void loginResponseNoPasswordOrHash() throws Exception {
        registerUser(TEST_USER, TEST_PASS);

        LoginRequest req = new LoginRequest();
        req.setUsername(TEST_USER);
        req.setPassword(TEST_PASS);

        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andReturn().getResponse().getContentAsString();

        assertFalse(body.toLowerCase().contains("password"));
        assertFalse(body.toLowerCase().contains(TEST_PASS));
        assertFalse(body.contains("$2a$"));
        assertFalse(body.contains("$2b$"));
    }

    @Test
    @Order(5)
    void validToken_passesVerification() throws Exception {
        registerUser(TEST_USER, TEST_PASS);

        LoginRequest req = new LoginRequest();
        req.setUsername(TEST_USER);
        req.setPassword(TEST_PASS);

        String responseBody = mockMvc.perform(post("/api/auth/login")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andReturn().getResponse().getContentAsString();

        String token = objectMapper.readTree(responseBody).path("data").path("token").asText();

        assertTrue(jwtService.validateToken(token), "Generated token should pass verification");

        Long userId = jwtService.extractUserId(token);
        assertNotNull(userId);

        User user = userMapper.selectOne(null);
        assertEquals(user.getId(), userId);
    }

    @Test
    @Order(6)
    void expiredToken_failsVerification() {
        SecretKey key = hmacShaKeyFor(
                "tripmate-dev-secret-key-for-hs256-must-be-at-least-32-bytes-long-enough".getBytes(StandardCharsets.UTF_8)
        );

        String expiredToken = Jwts.builder()
                .subject("1")
                .issuedAt(new Date(System.currentTimeMillis() - 10 * 60 * 1000L))
                .expiration(new Date(System.currentTimeMillis() - 5 * 60 * 1000L))
                .signWith(key, Jwts.SIG.HS256)
                .compact();

        assertFalse(jwtService.validateToken(expiredToken), "Expired token should fail verification");
    }

    @Test
    @Order(7)
    void tamperedToken_failsVerification() throws Exception {
        registerUser(TEST_USER, TEST_PASS);

        LoginRequest req = new LoginRequest();
        req.setUsername(TEST_USER);
        req.setPassword(TEST_PASS);

        String responseBody = mockMvc.perform(post("/api/auth/login")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andReturn().getResponse().getContentAsString();

        String token = objectMapper.readTree(responseBody).path("data").path("token").asText();

        String[] parts = token.split("\\.");
        assertTrue(parts.length == 3, "Token should have 3 parts");

        char firstChar = parts[1].charAt(0);
        char newChar = (firstChar == 'A') ? 'B' : 'A';
        String tamperedPayload = newChar + parts[1].substring(1);
        String tamperedToken = parts[0] + "." + tamperedPayload + "." + parts[2];

        assertNotEquals(token, tamperedToken);
        assertFalse(jwtService.validateToken(tamperedToken), "Tampered token should fail verification");
    }

    @Test
    @Order(8)
    void malformedToken_safeHandling() {
        assertDoesNotThrow(() -> jwtService.validateToken(null));
        assertFalse(jwtService.validateToken(null));

        assertDoesNotThrow(() -> jwtService.validateToken(""));
        assertFalse(jwtService.validateToken(""));

        assertDoesNotThrow(() -> jwtService.validateToken("not.a.valid.jwt"));
        assertFalse(jwtService.validateToken("not.a.valid.jwt"));

        assertDoesNotThrow(() -> jwtService.validateToken("header.payload"));
        assertFalse(jwtService.validateToken("header.payload"));

        assertDoesNotThrow(() -> jwtService.validateToken("eyJhbGciOiJIUzI1NiJ9.invalidpayload.invalidsig"));
        assertFalse(jwtService.validateToken("eyJhbGciOiJIUzI1NiJ9.invalidpayload.invalidsig"));
    }

    @Test
    @Order(9)
    void generateToken_validJwtStructure() throws Exception {
        registerUser(TEST_USER, TEST_PASS);
        User user = userMapper.selectOne(null);

        String token = jwtService.generateToken(user.getId());

        assertNotNull(token);
        assertTrue(token.split("\\.").length == 3, "Token should have 3 parts separated by dots");

        Claims claims = jwtService.parseAndValidate(token);
        assertEquals(String.valueOf(user.getId()), claims.getSubject());
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
        assertTrue(claims.getExpiration().after(claims.getIssuedAt()));
    }

    private void registerUser(String username, String password) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(ENCODER.encode(password));
        user.setCreatedAt(java.time.LocalDateTime.now());
        userMapper.insert(user);
    }
}