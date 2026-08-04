package com.campus.lostandfound.performance;

import com.campus.lostandfound.dto.CreatePostRequest;
import com.campus.lostandfound.dto.LoginRequest;
import com.campus.lostandfound.dto.RegisterRequest;
import com.campus.lostandfound.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PerformanceTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthService authService;

    private static String authToken;

    @BeforeEach
    void beforeEach() throws Exception {
        try {
            RegisterRequest registerRequest = new RegisterRequest();
            registerRequest.setStudentId("PERF_TEST_USER");
            registerRequest.setPassword("password123");
            registerRequest.setName("性能测试用户");
            registerRequest.setDepartment("计算机学院");
            registerRequest.setContact("13900139002");
            authService.register(registerRequest);
        } catch (Exception e) {
        }

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setStudentId("PERF_TEST_USER");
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

    private CreatePostRequest createPostRequest(String itemName) {
        CreatePostRequest request = new CreatePostRequest();
        request.setType("LOST");
        request.setItemName(itemName);
        request.setCategory("电子产品");
        request.setLocation("测试位置");
        request.setDescription("测试描述");
        request.setEventTime(LocalDateTime.now());
        return request;
    }

    @Test
    @Order(1)
    @DisplayName("性能测试 - 单接口响应时间")
    void testSingleApiResponseTime() throws Exception {
        long totalTime = 0;
        int iterations = 10;

        for (int i = 0; i < iterations; i++) {
            long startTime = System.currentTimeMillis();
            mockMvc.perform(get("/api/posts")
                            .param("page", "1")
                            .param("size", "10"))
                    .andExpect(status().isOk());
            long endTime = System.currentTimeMillis();
            totalTime += (endTime - startTime);
        }

        double avgTime = totalTime / (double) iterations;
        System.out.println("【性能测试】单接口平均响应时间: " + avgTime + "ms");

        Assertions.assertTrue(avgTime < 500, "平均响应时间应小于500ms，实际: " + avgTime + "ms");
    }

    @Test
    @Order(2)
    @DisplayName("性能测试 - 创建帖子响应时间")
    void testCreatePostResponseTime() throws Exception {
        long totalTime = 0;
        int iterations = 5;

        for (int i = 0; i < iterations; i++) {
            CreatePostRequest request = createPostRequest("性能测试物品" + i);

            long startTime = System.currentTimeMillis();
            mockMvc.perform(post("/api/posts")
                            .header("Authorization", "Bearer " + authToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());
            long endTime = System.currentTimeMillis();
            totalTime += (endTime - startTime);
        }

        double avgTime = totalTime / (double) iterations;
        System.out.println("【性能测试】创建帖子平均响应时间: " + avgTime + "ms");

        Assertions.assertTrue(avgTime < 1000, "创建帖子平均响应时间应小于1000ms，实际: " + avgTime + "ms");
    }

    @Test
    @Order(3)
    @DisplayName("性能测试 - 并发请求测试(5用户)")
    void testConcurrentRequests_5Users() throws Exception {
        int threadCount = 5;
        int requestCount = 10;

        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        List<Future<Long>> futures = new ArrayList<>();

        for (int t = 0; t < threadCount; t++) {
            futures.add(executorService.submit(() -> {
                long totalTime = 0;
                for (int i = 0; i < requestCount; i++) {
                    long startTime = System.currentTimeMillis();
                    try {
                        mockMvc.perform(get("/api/posts")
                                        .param("page", "1")
                                        .param("size", "10"))
                                .andExpect(status().isOk());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    long endTime = System.currentTimeMillis();
                    totalTime += (endTime - startTime);
                }
                return totalTime;
            }));
        }

        executorService.shutdown();
        executorService.awaitTermination(2, TimeUnit.MINUTES);

        long totalTime = 0;
        for (Future<Long> future : futures) {
            totalTime += future.get();
        }

        double avgTime = totalTime / (double) (threadCount * requestCount);
        System.out.println("【性能测试】5并发用户平均响应时间: " + avgTime + "ms");

        Assertions.assertTrue(avgTime < 1000, "5并发用户平均响应时间应小于1000ms，实际: " + avgTime + "ms");
    }

    @Test
    @Order(4)
    @DisplayName("性能测试 - 并发请求测试(10用户)")
    void testConcurrentRequests_10Users() throws Exception {
        int threadCount = 10;
        int requestCount = 10;

        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        List<Future<Long>> futures = new ArrayList<>();

        for (int t = 0; t < threadCount; t++) {
            futures.add(executorService.submit(() -> {
                long totalTime = 0;
                for (int i = 0; i < requestCount; i++) {
                    long startTime = System.currentTimeMillis();
                    try {
                        mockMvc.perform(get("/api/posts")
                                        .param("page", "1")
                                        .param("size", "10"))
                                .andExpect(status().isOk());
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                    long endTime = System.currentTimeMillis();
                    totalTime += (endTime - startTime);
                }
                return totalTime;
            }));
        }

        executorService.shutdown();
        executorService.awaitTermination(2, TimeUnit.MINUTES);

        long totalTime = 0;
        for (Future<Long> future : futures) {
            totalTime += future.get();
        }

        double avgTime = totalTime / (double) (threadCount * requestCount);
        System.out.println("【性能测试】10并发用户平均响应时间: " + avgTime + "ms");

        Assertions.assertTrue(avgTime < 2000, "10并发用户平均响应时间应小于2000ms，实际: " + avgTime + "ms");
    }

    @Test
    @Order(5)
    @DisplayName("性能测试 - 登录接口响应时间")
    void testLoginResponseTime() throws Exception {
        long totalTime = 0;
        int iterations = 10;

        for (int i = 0; i < iterations; i++) {
            LoginRequest loginRequest = new LoginRequest();
            loginRequest.setStudentId("PERF_TEST_USER");
            loginRequest.setPassword("password123");

            long startTime = System.currentTimeMillis();
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(loginRequest)))
                    .andExpect(status().isOk());
            long endTime = System.currentTimeMillis();
            totalTime += (endTime - startTime);
        }

        double avgTime = totalTime / (double) iterations;
        System.out.println("【性能测试】登录接口平均响应时间: " + avgTime + "ms");

        Assertions.assertTrue(avgTime < 500, "登录接口平均响应时间应小于500ms，实际: " + avgTime + "ms");
    }
}