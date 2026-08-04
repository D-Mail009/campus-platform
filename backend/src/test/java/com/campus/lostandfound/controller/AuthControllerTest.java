package com.campus.lostandfound.controller;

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
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AuthService authService;

    private static final String TEST_STUDENT_ID = "TEST001";
    private static final String TEST_PASSWORD = "password123";

    @AfterEach
    void tearDown() {
        List<User> users = userMapper.selectList(null);
        for (User user : users) {
            if (TEST_STUDENT_ID.equals(user.getStudentId())) {
                userMapper.deleteById(user.getId());
            }
        }
    }

    @Test
    @Order(1)
    @DisplayName("用户注册 - 成功注册新用户")
    void testRegister_Success() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setStudentId(TEST_STUDENT_ID);
        request.setPassword(TEST_PASSWORD);
        request.setName("测试用户");
        request.setDepartment("计算机学院");
        request.setContact("13800138000");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.studentId").value(TEST_STUDENT_ID));
    }

    @Test
    @Order(2)
    @DisplayName("用户注册 - 重复注册")
    void testRegister_DuplicateStudentId() throws Exception {
        RegisterRequest request1 = new RegisterRequest();
        request1.setStudentId(TEST_STUDENT_ID);
        request1.setPassword(TEST_PASSWORD);
        request1.setName("测试用户1");
        request1.setDepartment("计算机学院");
        request1.setContact("13800138001");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isOk());

        RegisterRequest request2 = new RegisterRequest();
        request2.setStudentId(TEST_STUDENT_ID);
        request2.setPassword("password456");
        request2.setName("测试用户2");
        request2.setDepartment("软件学院");
        request2.setContact("13800138002");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409));
    }

    @Test
    @Order(3)
    @DisplayName("用户注册 - 必填字段为空")
    void testRegister_EmptyFields() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setStudentId("");
        request.setPassword("");
        request.setName("");
        request.setDepartment("");
        request.setContact("");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @Order(4)
    @DisplayName("用户登录 - 成功登录")
    void testLogin_Success() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setStudentId(TEST_STUDENT_ID);
        registerRequest.setPassword(TEST_PASSWORD);
        registerRequest.setName("测试用户");
        registerRequest.setDepartment("计算机学院");
        registerRequest.setContact("13800138000");
        authService.register(registerRequest);

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setStudentId(TEST_STUDENT_ID);
        loginRequest.setPassword(TEST_PASSWORD);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.studentId").value(TEST_STUDENT_ID));
    }

    @Test
    @Order(5)
    @DisplayName("用户登录 - 密码错误")
    void testLogin_WrongPassword() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setStudentId(TEST_STUDENT_ID);
        registerRequest.setPassword(TEST_PASSWORD);
        registerRequest.setName("测试用户");
        registerRequest.setDepartment("计算机学院");
        registerRequest.setContact("13800138000");
        authService.register(registerRequest);

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setStudentId(TEST_STUDENT_ID);
        loginRequest.setPassword("wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    @Order(6)
    @DisplayName("用户登录 - 用户不存在")
    void testLogin_UserNotFound() throws Exception {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setStudentId("NONEXISTENT");
        loginRequest.setPassword("password123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    @Order(7)
    @DisplayName("获取下一个学号 - 正常获取")
    void testGetNextStudentId_Success() throws Exception {
        mockMvc.perform(get("/api/auth/next-student-id"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isNotEmpty());
    }
}