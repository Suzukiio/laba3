package com.example.laba3;

public class MemberList {

    private String name;
    private long remainingTime;
    private boolean isRunning;

    public static final long DURATION = 45 * 60 * 1000;

    public MemberList(String name) {
        this.name = name;
        this.remainingTime = DURATION;
        this.isRunning = false;
    }

    public String getName() {
        return name;
    }

    public long getRemainingTime() {
        return remainingTime;
    }

    public void setRemainingTime(long remainingTime) {
        this.remainingTime = Math.max(0, remainingTime);
    }

    public boolean isRunning() {
        return isRunning;
    }

    public void setRunning(boolean running) {
        isRunning = running;
    }

    public void reset() {
        remainingTime = DURATION;
        isRunning = false;
    }
}
