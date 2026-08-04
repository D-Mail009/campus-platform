package com.campus.lostandfound.report;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public class TestReportGenerator {

    private final Map<String, TestResult> testResults = new LinkedHashMap<>();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void addTestResult(String testName, boolean passed, String message, long responseTime) {
        testResults.put(testName, new TestResult(testName, passed, message, responseTime));
    }

    public void addTestResult(String testName, boolean passed, String message) {
        addTestResult(testName, passed, message, 0);
    }

    public void generateReport(String filePath) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("# 智慧校园综合服务平台测试报告\n\n");
            writer.write("## 📅 测试执行信息\n\n");
            writer.write("- **测试生成时间**: " + LocalDateTime.now().format(formatter) + "\n");
            writer.write("- **测试环境**: Windows 10/11 | JDK 17 | MySQL 8.0 | Redis 7.0\n\n");

            long passedCount = testResults.values().stream().filter(TestResult::isPassed).count();
            long failedCount = testResults.size() - passedCount;
            double passRate = testResults.isEmpty() ? 0 : (passedCount * 100.0 / testResults.size());

            writer.write("## 📊 测试结果统计\n\n");
            writer.write("| 指标 | 数值 |\n");
            writer.write("|------|------|\n");
            writer.write("| 总用例数 | " + testResults.size() + " |\n");
            writer.write("| 通过 | " + passedCount + " |\n");
            writer.write("| 失败 | " + failedCount + " |\n");
            writer.write("| 通过率 | " + String.format("%.1f%%", passRate) + " |\n\n");

            writer.write("## ✅ 功能测试结果\n\n");
            writer.write("### 用户认证模块\n");
            writeSectionResults(writer, "用户认证");

            writer.write("### 失物招领模块\n");
            writeSectionResults(writer, "失物招领");

            writer.write("### 二手交易模块\n");
            writeSectionResults(writer, "二手交易");

            writer.write("## ⚡ 性能测试结果\n\n");
            writeSectionResults(writer, "性能");

            writer.write("## 🔒 安全性测试结果\n\n");
            writeSectionResults(writer, "安全");

            writer.write("## 📝 测试详情\n\n");
            for (TestResult result : testResults.values()) {
                writer.write("### " + result.getTestName() + "\n");
                writer.write("- **状态**: " + (result.isPassed() ? "✅ 通过" : "❌ 失败") + "\n");
                if (result.getResponseTime() > 0) {
                    writer.write("- **响应时间**: " + result.getResponseTime() + "ms\n");
                }
                if (result.getMessage() != null && !result.getMessage().isEmpty()) {
                    writer.write("- **备注**: " + result.getMessage() + "\n");
                }
                writer.write("\n");
            }

            writer.write("## 🎯 测试总结\n\n");
            if (failedCount == 0) {
                writer.write("- **总体评价**: 所有测试通过！\n");
                writer.write("- **建议**: 系统稳定性良好，可以进入下一阶段测试或部署。\n");
            } else {
                writer.write("- **总体评价**: 存在失败测试用例，需要修复。\n");
                writer.write("- **主要问题**: " + failedCount + " 个测试用例失败\n");
                writer.write("- **改进建议**: 请检查失败的测试用例，修复相关问题后重新测试。\n");
            }
        }
    }

    private void writeSectionResults(BufferedWriter writer, String sectionPrefix) throws IOException {
        writer.write("| 测试项 | 状态 |\n");
        writer.write("|--------|------|\n");
        for (TestResult result : testResults.values()) {
            if (result.getTestName().contains(sectionPrefix)) {
                writer.write("| " + result.getTestName().replace(sectionPrefix + " - ", "") + " | " +
                        (result.isPassed() ? "✅" : "❌") + " |\n");
            }
        }
        writer.write("\n");
    }

    public static class TestResult {
        private final String testName;
        private final boolean passed;
        private final String message;
        private final long responseTime;

        public TestResult(String testName, boolean passed, String message, long responseTime) {
            this.testName = testName;
            this.passed = passed;
            this.message = message;
            this.responseTime = responseTime;
        }

        public String getTestName() {
            return testName;
        }

        public boolean isPassed() {
            return passed;
        }

        public String getMessage() {
            return message;
        }

        public long getResponseTime() {
            return responseTime;
        }
    }
}