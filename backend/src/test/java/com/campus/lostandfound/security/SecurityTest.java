package com.campus.lostandfound.security;

import com.campus.lostandfound.dto.CreatePostRequest;
import com.campus.lostandfound.dto.LoginRequest;
import com.campus.lostandfound.dto.RegisterRequest;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.mapper.UserMapper;
import com.campus.lostandfound.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthService authService;

    @Autowired
    private UserMapper userMapper;

    private static String authToken;
    private static Long testUserId;

    @BeforeEach
    void beforeEach() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setStudentId("SECURITY_TEST_USER");
        registerRequest.setPassword("password123");
        registerRequest.setName("安全测试用户");
        registerRequest.setDepartment("计算机学院");
        registerRequest.setContact("13900139003");

        try {
            User user = authService.register(registerRequest);
            testUserId = user.getId();
        } catch (Exception e) {
            List<User> users = userMapper.selectList(null);
            for (User u : users) {
                if ("SECURITY_TEST_USER".equals(u.getStudentId())) {
                    testUserId = u.getId();
                    break;
                }
            }
        }

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setStudentId("SECURITY_TEST_USER");
        loginRequest.setPassword("password123");

        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        authToken = objectMapper.readTree(response).get("data").get("token").asText();
    }

    @AfterEach
    void tearDown() {
        if (testUserId != null) {
            userMapper.deleteById(testUserId);
        }
    }

    private CreatePostRequest createPostRequest() {
        CreatePostRequest request = new CreatePostRequest();
        request.setType("LOST");
        request.setItemName("测试物品");
        request.setCategory("其他");
        request.setLocation("测试位置");
        request.setDescription("测试描述");
        request.setEventTime(LocalDateTime.now());
        return request;
    }

    @Test
    @Order(1)
    @DisplayName("安全性测试 - 未登录用户无法访问需要认证的接口")
    void testUnauthorizedAccess() throws Exception {
        CreatePostRequest request = createPostRequest();

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(2)
    @DisplayName("安全性测试 - 使用无效Token访问")
    void testInvalidToken() throws Exception {
        CreatePostRequest request = createPostRequest();

        mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer invalid_token_123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(3)
    @DisplayName("安全性测试 - 普通用户无法访问管理员接口")
    void testAdminAccessDenied() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(4)
    @DisplayName("安全性测试 - SQL注入攻击尝试")
    void testSqlInjectionAttack() throws Exception {
        mockMvc.perform(get("/api/posts/search")
                        .param("keyword", "' OR '1'='1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(5)
    @DisplayName("安全性测试 - SQL注入攻击尝试2")
    void testSqlInjectionAttack2() throws Exception {
        mockMvc.perform(get("/api/posts/search")
                        .param("keyword", "UNION SELECT 1,2,3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(6)
    @DisplayName("安全性测试 - XSS攻击尝试")
    void testXssAttack() throws Exception {
        CreatePostRequest request = createPostRequest();
        request.setItemName("<script>alert('XSS')</script>");
        request.setDescription("<img src=x onerror=alert(1)>");

        mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(7)
    @DisplayName("安全性测试 - 路径遍历攻击尝试")
    void testPathTraversalAttack() throws Exception {
        mockMvc.perform(get("/api/upload/../../etc/passwd"))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(8)
    @DisplayName("安全性测试 - 空Token访问")
    void testEmptyToken() throws Exception {
        CreatePostRequest request = createPostRequest();

        mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer ")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(9)
    @DisplayName("安全性测试 - 没有Bearer前缀的Token")
    void testTokenWithoutBearerPrefix() throws Exception {
        CreatePostRequest request = createPostRequest();

        mockMvc.perform(post("/api/posts")
                        .header("Authorization", authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(10)
    @DisplayName("安全性测试 - 密码强度验证")
    void testPasswordValidation() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setStudentId("WEAK_PASS_USER");
        request.setPassword("123");
        request.setName("弱密码用户");
        request.setDepartment("计算机学院");
        request.setContact("13900139004");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(11)
    @DisplayName("安全性测试 - 手机号格式验证")
    void testPhoneValidation() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setStudentId("INVALID_PHONE_USER");
        request.setPassword("password123");
        request.setName("无效手机号用户");
        request.setDepartment("计算机学院");
        request.setContact("invalid-phone");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(12)
    @DisplayName("安全性测试 - 跨域请求测试")
    void testCors() throws Exception {
        mockMvc.perform(options("/api/posts")
                        .header("Origin", "http://evil.com")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk());
    }
}