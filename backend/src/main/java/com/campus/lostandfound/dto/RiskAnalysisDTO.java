package com.campus.lostandfound.dto;

import java.util.List;

public class RiskAnalysisDTO {

    private List<HighRiskCategory> highRiskCategories;
    private List<String> riskTips;

    public List<HighRiskCategory> getHighRiskCategories() {
        return highRiskCategories;
    }

    public void setHighRiskCategories(List<HighRiskCategory> highRiskCategories) {
        this.highRiskCategories = highRiskCategories;
    }

    public List<String> getRiskTips() {
        return riskTips;
    }

    public void setRiskTips(List<String> riskTips) {
        this.riskTips = riskTips;
    }

    public static class HighRiskCategory {
        private String category;
        private int count;
        private String riskLevel;

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public String getRiskLevel() {
            return riskLevel;
        }

        public void setRiskLevel(String riskLevel) {
            this.riskLevel = riskLevel;
        }
    }
}