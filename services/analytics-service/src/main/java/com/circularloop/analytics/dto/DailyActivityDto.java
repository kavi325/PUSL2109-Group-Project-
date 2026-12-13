package com.circularloop.analytics.dto;

public class DailyActivityDto {

    private String date;
    private int eventCount;
    private String summary;

    public DailyActivityDto() {
    }

    public DailyActivityDto(String date, int eventCount, String summary) {
        this.date = date;
        this.eventCount = eventCount;
        this.summary = summary;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getEventCount() {
        return eventCount;
    }

    public void setEventCount(int eventCount) {
        this.eventCount = eventCount;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }
}
