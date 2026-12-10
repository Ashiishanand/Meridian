package com.meridian.service;

import com.meridian.dao.GoalDAO;
import com.meridian.dao.TimeEntryDAO;
import com.meridian.model.FocusInsight;
import com.meridian.model.Goal;
import com.meridian.model.GoalStatus;
import com.meridian.model.PaceForecast;
import com.meridian.model.ProgressSummary;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Builds the progress summary shown on the user dashboard. */
public class ProgressService {

    private final GoalDAO goalDAO = new GoalDAO();
    /** Number of recent days used to measure the user's pace for the forecast. */
    static final int PACE_WINDOW_DAYS = 7;

    private final TimeEntryDAO timeEntryDAO = new TimeEntryDAO();

    /**
     * Collects goal counts, total hours, streak, the last 7 days of hours, a deadline
     * forecast for every goal and the best focus hours for one user.
     */
    public ProgressSummary summarize(int userId) {
        List<Goal> goals = goalDAO.findByUser(userId);
        attachForecasts(userId, goals);

        // Count goals per status, starting every status at 0
        Map<GoalStatus, Integer> byStatus = new EnumMap<>(GoalStatus.class);
        for (GoalStatus status : GoalStatus.values()) {
            byStatus.put(status, 0);
        }
        for (Goal goal : goals) {
            byStatus.merge(goal.getStatus(), 1, Integer::sum);
        }

        return new ProgressSummary(
                goals,
                byStatus.get(GoalStatus.ACTIVE),
                byStatus.get(GoalStatus.COMPLETED),
                byStatus.get(GoalStatus.OVERDUE),
                timeEntryDAO.totalHours(userId),
                calculateStreak(timeEntryDAO.loggedDates(userId)),
                timeEntryDAO.hoursPerDay(userId, 7),
                FocusInsight.from(timeEntryDAO.findByUser(userId)));
    }

    /**
     * Adds a deadline risk forecast to each goal, based on the hours the user logged
     * on that goal during the last {@link #PACE_WINDOW_DAYS} days.
     */
    public void attachForecasts(int userId, List<Goal> goals) {
        Map<Integer, Double> recent = timeEntryDAO.recentHoursByGoal(userId, PACE_WINDOW_DAYS);
        LocalDate today = LocalDate.now();
        for (Goal goal : goals) {
            double hours = recent.getOrDefault(goal.getId(), 0.0);
            goal.setForecast(PaceForecast.forGoal(goal, hours, PACE_WINDOW_DAYS, today));
        }
    }

    /**
     * Counts how many days in a row the user has logged time.
     *
     * If nothing is logged yet today the count starts from yesterday, so the streak
     * is not lost just because the user has not worked yet today.
     */
    private int calculateStreak(Set<LocalDate> dates) {
        LocalDate day = LocalDate.now();
        if (!dates.contains(day)) {
            day = day.minusDays(1);
        }
        int streak = 0;
        while (dates.contains(day)) {
            streak++;
            day = day.minusDays(1);
        }
        return streak;
    }
}
