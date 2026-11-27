package edu.cmpe202.analyzer;

public class AccessRecord implements EventRecord {
    private final String user;
    private final String door;
    private final String result;
    private final int durationMs;

    public AccessRecord(String user, String door, String result, int durationMs) {
        this.user = user;
        this.door = door;
        this.result = result;
        this.durationMs = durationMs;
    }

    public String getUser() {
        return user;
    }

    public String getDoor() {
        return door;
    }

    public String getResult() {
        return result;
    }

    public int getDurationMs() {
        return durationMs;
    }

    @Override
    public String getType() {
        return "access";
    }
}
