package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.CreatePostRequest;
import com.campus.lostandfound.dto.LoginRequest;
import com.campus.lostandfound.dto.RegisterRequest;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.mapper.ItemPostMapper;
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
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthService authService;

    @Autowired
    private ItemPostMapper itemPostMapper;

    @Autowired
    private UserMapper userMapper;

    private static String authToken;
    private static Long testUserId;

    @BeforeEach
    void beforeEach() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setStudentId("POST_TEST_USER");
        registerRequest.setPassword("password123");
        registerRequest.setName("帖子测试用户");
        registerRequest.setDepartment("计算机学院");
        registerRequest.setContact("13900139000");

        try {
            User user = authService.register(registerRequest);
            testUserId = user.getId();
        } catch (Exception e) {
            List<User> users = userMapper.selectList(null);
            for (User u : users) {
                if ("POST_TEST_USER".equals(u.getStudentId())) {
                    testUserId = u.getId();
                    break;
                }
            }
        }

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setStudentId("POST_TEST_USER");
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
            List<ItemPost> posts = itemPostMapper.selectList(null);
            for (ItemPost post : posts) {
                if (testUserId.equals(post.getUserId())) {
                    itemPostMapper.deleteById(post.getId());
                }
            }
            userMapper.deleteById(testUserId);
        }
    }

    private CreatePostRequest createPostRequest(String type, String itemName, String category, String location, String description) {
        CreatePostRequest request = new CreatePostRequest();
        request.setType(type);
        request.setItemName(itemName);
        request.setCategory(category);
        request.setLocation(location);
        request.setDescription(description);
        request.setEventTime(LocalDateTime.now());
        return request;
    }

    @Test
    @Order(1)
    @DisplayName("发布失物信息 - 成功发布")
    void testCreatePost_Lost_Success() throws Exception {
        CreatePostRequest request = createPostRequest("LOST", "校园卡", "证件", "图书馆", "红色校园卡套，学号2023001");

        mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.post.itemName").value("校园卡"))
                .andExpect(jsonPath("$.data.post.type").value("LOST"));
    }

    @Test
    @Order(2)
    @DisplayName("发布招领信息 - 成功发布")
    void testCreatePost_Found_Success() throws Exception {
        CreatePostRequest request = createPostRequest("FOUND", "钱包", "其他", "教学楼A栋", "黑色皮质钱包，内有身份证");

        mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.post.itemName").value("钱包"))
                .andExpect(jsonPath("$.data.post.type").value("FOUND"));
    }

    @Test
    @Order(3)
    @DisplayName("发布帖子 - 未登录用户")
    void testCreatePost_NotLoggedIn() throws Exception {
        CreatePostRequest request = createPostRequest("LOST", "钥匙", "其他", "食堂", "一串钥匙");

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(4)
    @DisplayName("获取帖子列表 - 成功获取")
    void testListPosts_Success() throws Exception {
        CreatePostRequest request = createPostRequest("LOST", "测试物品", "电子产品", "宿舍", "测试描述");

        mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/posts")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray());
    }

    @Test
    @Order(5)
    @DisplayName("搜索帖子 - 按关键词搜索")
    void testSearchPosts_ByKeyword() throws Exception {
        CreatePostRequest request = createPostRequest("LOST", "笔记本电脑", "电子产品", "图书馆", "MacBook Pro");

        mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/posts/search")
                        .param("keyword", "笔记本"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(6)
    @DisplayName("搜索帖子 - 按类型筛选")
    void testSearchPosts_ByType() throws Exception {
        mockMvc.perform(get("/api/posts/search")
                        .param("type", "LOST"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(7)
    @DisplayName("获取帖子详情 - 成功获取")
    void testGetPostDetail_Success() throws Exception {
        CreatePostRequest request = createPostRequest("FOUND", "手机", "电子产品", "体育馆", "iPhone 15");

        String createResponse = mockMvc.perform(post("/api/posts")
                        .header("Authorization", "Bearer " + authToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Long postId = objectMapper.readTree(createResponse).get("data").get("post").get("id").asLong();

        mockMvc.perform(get("/api/posts/{id}", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.itemName").value("手机"));
    }

    @Test
    @Order(8)
    @DisplayName("获取帖子详情 - 帖子不存在")
    void testGetPostDetail_NotFound() throws Exception {
        mockMvc.perform(get("/api/posts/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404));
    }
}