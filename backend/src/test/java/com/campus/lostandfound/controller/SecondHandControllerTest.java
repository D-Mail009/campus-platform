package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.LoginRequest;
import com.campus.lostandfound.dto.RegisterRequest;
import com.campus.lostandfound.dto.SecondHandItemRequest;
import com.campus.lostandfound.entity.SecondHandItem;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.mapper.SecondHandItemMapper;
import com.campus.lostandfound.mapper.UserMapper;
import com.campus.lostandfound.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SecondHandControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthService authService;

    @Autowired
    private SecondHandItemMapper secondHandItemMapper;

    @Autowired
    private UserMapper userMapper;

    private static String authToken;
    private static Long testUserId;

    @BeforeEach
    void beforeEach() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setStudentId("SECOND_HAND_TEST");
        registerRequest.setPassword("password123");
        registerRequest.setName("二手测试用户");
        registerRequest.setDepartment("计算机学院");
        registerRequest.setContact("13900139001");

        try {
            User user = authService.register(registerRequest);
            testUserId = user.getId();
        } catch (Exception e) {
            List<User> users = userMapper.selectList(null);
            for (User u : users) {
                if ("SECOND_HAND_TEST".equals(u.getStudentId())) {
                    testUserId = u.getId();
                    break;
                }
            }
        }

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setStudentId("SECOND_HAND_TEST");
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
            List<SecondHandItem> items = secondHandItemMapper.selectList(null);
            for (SecondHandItem item : items) {
                if (testUserId.equals(item.getUserId())) {
                    secondHandItemMapper.deleteById(item.getId());
                }
            }
            userMapper.deleteById(testUserId);
        }
    }

    @Test
    @Order(1)
    @DisplayName("发布二手商品 - 成功发布")
    void testCreateItem_Success() throws Exception {
        SecondHandItemRequest request = new SecondHandItemRequest();
        request.setTitle("无线耳机");
        request.setCategory("电子产品");
        request.setPrice(new BigDecimal("199.00"));
        request.setCondition("九成新");
        request.setDescription("使用半年，功能正常");

        mockMvc.perform(post("/api/second-hand")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.title").value("无线耳机"));
    }

    @Test
    @Order(2)
    @DisplayName("发布二手商品 - 未登录用户")
    void testCreateItem_NotLoggedIn() throws Exception {
        SecondHandItemRequest request = new SecondHandItemRequest();
        request.setTitle("书籍");
        request.setCategory("图书");
        request.setPrice(new BigDecimal("20.00"));
        request.setCondition("全新");
        request.setDescription("全新未拆封");

        mockMvc.perform(post("/api/second-hand")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(3)
    @DisplayName("浏览二手市场 - 成功获取列表")
    void testListItems_Success() throws Exception {
        SecondHandItemRequest request = new SecondHandItemRequest();
        request.setTitle("测试商品");
        request.setCategory("电子产品");
        request.setPrice(new BigDecimal("100.00"));
        request.setCondition("全新");
        request.setDescription("测试描述");

        mockMvc.perform(post("/api/second-hand")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/second-hand")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray());
    }

    @Test
    @Order(4)
    @DisplayName("搜索二手商品 - 按关键词搜索")
    void testSearchItems_ByKeyword() throws Exception {
        SecondHandItemRequest request = new SecondHandItemRequest();
        request.setTitle("机械键盘");
        request.setCategory("电子产品");
        request.setPrice(new BigDecimal("299.00"));
        request.setCondition("八成新");
        request.setDescription("RGB背光");

        mockMvc.perform(post("/api/second-hand")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/second-hand/search")
                        .param("keyword", "键盘"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(5)
    @DisplayName("搜索二手商品 - 按分类筛选")
    void testSearchItems_ByCategory() throws Exception {
        mockMvc.perform(get("/api/second-hand")
                        .param("category", "电子产品"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(6)
    @DisplayName("搜索二手商品 - 按价格排序")
    void testSearchItems_SortByPrice() throws Exception {
        mockMvc.perform(get("/api/second-hand")
                        .param("sortBy", "price"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(7)
    @DisplayName("获取商品详情 - 成功获取")
    void testGetItemDetail_Success() throws Exception {
        SecondHandItemRequest request = new SecondHandItemRequest();
        request.setTitle("平板电脑");
        request.setCategory("电子产品");
        request.setPrice(new BigDecimal("1500.00"));
        request.setCondition("九成新");
        request.setDescription("iPad Air");

        String createResponse = mockMvc.perform(post("/api/second-hand")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long itemId = objectMapper.readTree(createResponse).get("data").get("id").asLong();

        mockMvc.perform(get("/api/second-hand/{id}", itemId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.title").value("平板电脑"));
    }

    @Test
    @Order(8)
    @DisplayName("获取商品详情 - 商品不存在")
    void testGetItemDetail_NotFound() throws Exception {
        mockMvc.perform(get("/api/second-hand/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }

    @Test
    @Order(9)
    @DisplayName("编辑商品信息 - 成功编辑")
    void testUpdateItem_Success() throws Exception {
        SecondHandItemRequest createRequest = new SecondHandItemRequest();
        createRequest.setTitle("旧商品");
        createRequest.setCategory("其他");
        createRequest.setPrice(new BigDecimal("50.00"));
        createRequest.setCondition("五成新");
        createRequest.setDescription("描述");

        String createResponse = mockMvc.perform(post("/api/second-hand")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long itemId = objectMapper.readTree(createResponse).get("data").get("id").asLong();

        SecondHandItemRequest updateRequest = new SecondHandItemRequest();
        updateRequest.setTitle("更新后的商品");
        updateRequest.setCategory("电子产品");
        updateRequest.setPrice(new BigDecimal("80.00"));
        updateRequest.setCondition("八成新");
        updateRequest.setDescription("更新后的描述");

        mockMvc.perform(put("/api/second-hand/{id}", itemId)
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(10)
    @DisplayName("下架商品 - 成功下架")
    void testTakeDownItem_Success() throws Exception {
        SecondHandItemRequest request = new SecondHandItemRequest();
        request.setTitle("要下架的商品");
        request.setCategory("图书");
        request.setPrice(new BigDecimal("30.00"));
        request.setCondition("全新");
        request.setDescription("测试下架");

        String createResponse = mockMvc.perform(post("/api/second-hand")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long itemId = objectMapper.readTree(createResponse).get("data").get("id").asLong();

        mockMvc.perform(put("/api/second-hand/{id}/status", itemId)
                        .header("Authorization", "Bearer " + authToken)
                        .param("status", "OFF_SHELF"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}