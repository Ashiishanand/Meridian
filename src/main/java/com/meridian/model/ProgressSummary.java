package com.meridian.model;

import java.util.List;
import java.util.Map;

/**
 * Everything the user dashboard needs in one object: goal counts by status,
 * total hours, the current day streak and hours per day for the weekly chart.
 */
public class ProgressSummary {

    private final List<Goal> goals;
    private final int activeGoals;
    private final int completedGoals;
    private final int overdueGoals;
    private final double totalHours;
    private final int streak;
    // Ordered map of day label to hours, oldest day first
    private final Map<String, Double> hoursPerDay;
    private final FocusInsight focusInsight;

    public ProgressSummary(List<Goal> goals, int activeGoals, int completedGoals, int overdueGoals,
                           double totalHours, int streak, Map<String, Double> hoursPerDay,
                           FocusInsight focusInsight) {
        this.goals = goals;
        this.activeGoals = activeGoals;
        this.completedGoals = completedGoals;
        this.overdueGoals = overdueGoals;
        this.totalHours = totalHours;
        this.streak = streak;
        this.hoursPerDay = hoursPerDay;
        this.focusInsight = focusInsight;
    }

    public List<Goal> getGoals() { return goals; }
    public int getTotalGoals() { return goals.size(); }
    public int getActiveGoals() { return activeGoals; }
    public int getCompletedGoals() { return completedGoals; }
    public int getOverdueGoals() { return overdueGoals; }
    public int getStreak() { return streak; }
    public Map<String, Double> getHoursPerDay() { return hoursPerDay; }
    public FocusInsight getFocusInsight() { return focusInsight; }

    public String getTotalHoursText() { return String.format("%.1f", totalHours); }

    /** @return the percentage of goals that are completed, 0 when there are no goals */
    public int getCompletionRate() {
        return goals.isEmpty() ? 0 : completedGoals * 100 / goals.size();
    }
}
