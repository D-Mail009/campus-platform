package com.campus.lostandfound.dto;

public class UserLostStats {

    private int lostCount;
    private String frequentLocations;
    private String timePattern;
    private String reminder;

    public int getLostCount() {
        return lostCount;
    }

    public void setLostCount(int lostCount) {
        if (lostCount < 0) {
            throw new IllegalArgumentException("失物次数不能为负数");
        }
        this.lostCount = lostCount;
    }

    public String getFrequentLocations() {
        return frequentLocations;
    }

    public void setFrequentLocations(String frequentLocations) {
        this.frequentLocations = frequentLocations;
    }

    public String getTimePattern() {
        return timePattern;
    }

    public void setTimePattern(String timePattern) {
        this.timePattern = timePattern;
    }

    public String getReminder() {
        return reminder;
    }

    public void setReminder(String reminder) {
        this.reminder = reminder;
    }
}
