package com.meridian.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** One block of time a user spent on a goal, with optional notes. */
public class TimeEntry {

    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private int id;
    private int goalId;
    // Joined from goals so the time log table can show the goal name
    private String goalName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String notes;

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getGoalId() { return goalId; }
    public void setGoalId(int goalId) { this.goalId = goalId; }

    public String getGoalName() { return goalName; }
    public void setGoalName(String goalName) { this.goalName = goalName; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    // Formatted values for the JSP
    public String getStartText() { return startTime.format(DISPLAY); }

    public String getEndText() { return endTime.format(DISPLAY); }

    /** @return the length of the entry in a compact form such as "1h 30m" or "45m" */
    public String getDurationText() {
        long minutes = Duration.between(startTime, endTime).toMinutes();
        long hours = minutes / 60;
        long rest = minutes % 60;
        if (hours == 0) {
            return rest + "m";
        }
        return rest == 0 ? hours + "h" : hours + "h " + rest + "m";
    }
}
