package com.merida.tecnm.sistem_gym.web.security;

import com.merida.tecnm.sistem_gym.domain.UserAccount;
import com.merida.tecnm.sistem_gym.domain.repository.UserRepository;
import com.merida.tecnm.sistem_gym.domain.service.GymUserDetailsService;
import com.merida.tecnm.sistem_gym.web.controller.AuthController;
import com.merida.tecnm.sistem_gym.web.exception.ApiExceptionHandler;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Real security chain, BCrypt, login and JWT; only the user repository and business routes are simulated.
class SecurityFlowTest {
    private static final String TEST_SECRET = Base64.getEncoder().encodeToString(new byte[32]);
    private static AnnotationConfigWebApplicationContext context;
    private static MockMvc mvc;
    private static UserRepository users;
    private static JsonMapper mapper;
    private static String adminHash;
    private static String userHash;
    private UserAccount admin;
    private UserAccount user;

    @BeforeAll
    static void startContext() {
        context = new AnnotationConfigWebApplicationContext();
        context.setServletContext(new MockServletContext());
        context.setEnvironment(new MockEnvironment().withProperty("security.jwt.secret", TEST_SECRET));
        context.register(Fixture.class, SecurityConfig.class, JwtUtil.class, SecurityErrorHandler.class,
                GymUserDetailsService.class, AuthController.class, ApiExceptionHandler.class);
        context.refresh();
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        users = context.getBean(UserRepository.class);
        mapper = context.getBean(JsonMapper.class);
        var encoder = context.getBean(PasswordEncoder.class);
        adminHash = encoder.encode("AdminGym2026!");
        userHash = encoder.encode("UserGym2026!");
    }

    @AfterAll
    static void closeContext() {
        if (context != null) { context.close(); }
    }

    @BeforeEach
    void prepareUsers() {
        reset(users);
        admin = account("admin", "ADMIN", adminHash);
        user = account("user", "USER", userHash);
        when(users.findByUsername(anyString())).thenAnswer(invocation -> {
            String name = invocation.getArgument(0);
            return Optional.ofNullable(Map.of("admin", admin, "user", user).get(name));
        });
    }

    @Test
    void validLoginReturnsUsableTokenWithoutCredentialsOrSession() throws Exception {
        String token = login("user", "UserGym2026!");

        mvc.perform(get("/members").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(cookie().doesNotExist("JSESSIONID"));
        assertEquals("user", context.getBean(JwtUtil.class).getUsername(token));
    }

    @ParameterizedTest
    @ValueSource(strings = {"user", "missing"})
    void invalidCredentialsReturn401(String username) throws Exception {
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("username", username, "password", "incorrect"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.accessToken").doesNotExist());
    }

    @Test
    void inactiveUserCannotLogin() throws Exception {
        user.setActive(false);
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"user\",\"password\":\"UserGym2026!\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void incorrectMultibytePasswordDoesNotCauseServerError() throws Exception {
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("username", "user", "password", "あ".repeat(72)))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void missingLoginFieldsReturn400() throws Exception {
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void protectedRouteWithoutTokenReturnsJson401WithoutSession() throws Exception {
        mvc.perform(get("/members"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Bearer"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/members"))
                .andExpect(cookie().doesNotExist("JSESSIONID"));
    }

    @Test
    void basicCredentialsDoNotAuthenticateJwtApi() throws Exception {
        String basic = Base64.getEncoder().encodeToString("user:UserGym2026!".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        mvc.perform(get("/members").header("Authorization", "Basic " + basic))
                .andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid", "", "a.b.c"})
    void malformedTokenReturns401(String token) throws Exception {
        mvc.perform(get("/members").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void expiredTokenReturns401() throws Exception {
        var now = Instant.now();
        String token = Jwts.builder().issuer("sistem-gym").subject("user")
                .issuedAt(Date.from(now.minusSeconds(120))).expiration(Date.from(now.minusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(new byte[32]), Jwts.SIG.HS256).compact();
        mvc.perform(get("/members").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void forgedSignatureReturns401() throws Exception {
        byte[] anotherKey = new byte[32];
        anotherKey[0] = 1;
        String token = Jwts.builder().issuer("sistem-gym").subject("user")
                .expiration(Date.from(Instant.now().plusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(anotherKey), Jwts.SIG.HS256).compact();
        mvc.perform(get("/members").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/members", "/plans", "/memberships"})
    void userCanReadCatalogsAndMemberships(String path) throws Exception {
        mvc.perform(get(path).header("Authorization", "Bearer " + login("user", "UserGym2026!")))
                .andExpect(status().isOk());
    }

    @Test
    void userCanRegisterMembership() throws Exception {
        mvc.perform(post("/memberships").header("Authorization", "Bearer " + login("user", "UserGym2026!")))
                .andExpect(status().isCreated());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/members", "/plans"})
    void userCannotCreateCatalogEntries(String path) throws Exception {
        mvc.perform(post(path).header("Authorization", "Bearer " + login("user", "UserGym2026!")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @ParameterizedTest
    @CsvSource({"PUT,/members/1", "PUT,/plans/1", "PUT,/memberships/1",
            "DELETE,/members/1", "DELETE,/plans/1", "DELETE,/memberships/1"})
    void userCannotUpdateOrDelete(String method, String path) throws Exception {
        var request = method.equals("PUT") ? put(path) : delete(path);
        mvc.perform(request.header("Authorization", "Bearer " + login("user", "UserGym2026!")))
                .andExpect(status().isForbidden());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/members", "/plans", "/memberships"})
    void adminCanCreateWithoutCsrfToken(String path) throws Exception {
        mvc.perform(post(path).header("Authorization", "Bearer " + login("admin", "AdminGym2026!")))
                .andExpect(status().isCreated());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/members/1", "/plans/1", "/memberships/1"})
    void adminCanUpdateAndDelete(String path) throws Exception {
        String token = login("admin", "AdminGym2026!");
        mvc.perform(put(path).header("Authorization", "Bearer " + token)).andExpect(status().isOk());
        mvc.perform(delete(path).header("Authorization", "Bearer " + token)).andExpect(status().isNoContent());
    }

    @Test
    void disablingUserInvalidatesExistingToken() throws Exception {
        String token = login("user", "UserGym2026!");
        user.setActive(false);
        mvc.perform(get("/members").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @ParameterizedTest
    @ValueSource(strings = {"/swagger-ui.html", "/v3/api-docs"})
    void documentationIsPublic(String path) throws Exception {
        mvc.perform(get(path)).andExpect(status().isOk());
    }

    private String login(String username, String password) throws Exception {
        String response = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("username", username, "password", password))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(cookie().doesNotExist("JSESSIONID"))
                .andReturn().getResponse().getContentAsString();
        return (String) mapper.readValue(response, Map.class).get("accessToken");
    }

    private UserAccount account(String username, String role, String hash) {
        var account = new UserAccount();
        account.setUsername(username);
        account.setRole(role);
        account.setPasswordHash(hash);
        account.setActive(true);
        return account;
    }

    @Configuration
    @EnableWebMvc
    static class Fixture {
        @Bean UserRepository userRepository() { return mock(UserRepository.class); }
        @Bean JsonMapper jsonMapper() { return JsonMapper.builder().build(); }
        @Bean ProbeController probeController() { return new ProbeController(); }
    }

    @RestController
    static class ProbeController {
        @GetMapping({"/members", "/plans", "/memberships", "/swagger-ui.html", "/v3/api-docs"})
        public Map<String, Boolean> get() { return Map.of("ok", true); }

        @PostMapping({"/members", "/plans", "/memberships"})
        public ResponseEntity<Void> create() { return ResponseEntity.status(201).build(); }

        @PutMapping({"/members/{id}", "/plans/{id}", "/memberships/{id}"})
        public ResponseEntity<Void> update() { return ResponseEntity.ok().build(); }

        @DeleteMapping({"/members/{id}", "/plans/{id}", "/memberships/{id}"})
        public ResponseEntity<Void> delete() { return ResponseEntity.noContent().build(); }
    }
}
