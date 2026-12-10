package com.meridian.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Deadline risk forecast for one goal.
 *
 * Instead of only reporting a goal as overdue once the deadline has passed, the forecast
 * compares the user's recent pace (hours per day over the last few days) with the pace the
 * goal still needs, predicts the finish date and warns early when the goal is slipping.
 *
 * The calculation is pure Java with no database access, so it is fully unit tested.
 */
public final class PaceForecast {

    /** How the goal is expected to end up. */
    public enum Risk {
        /** At the current pace the goal finishes on or before the deadline. */
        ON_TRACK,
        /** Projected to finish late, but the pace is close to what is needed. */
        AT_RISK,
        /** Projected to finish well after the deadline, or no recent work at all. */
        BEHIND,
        /** The target has been reached. */
        DONE,
        /** The deadline has passed before the target was reached. */
        MISSED
    }

    /** A pace at or above this share of the required pace counts as "at risk" rather than "behind". */
    static final double AT_RISK_RATIO = 0.75;

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd MMM");

    private final Risk risk;
    private final double pacePerDay;
    private final double requiredPerDay;
    private final LocalDate projectedFinish;
    private final String message;

    private PaceForecast(Risk risk, double pacePerDay, double requiredPerDay,
                         LocalDate projectedFinish, String message) {
        this.risk = risk;
        this.pacePerDay = pacePerDay;
        this.requiredPerDay = requiredPerDay;
        this.projectedFinish = projectedFinish;
        this.message = message;
    }

    /**
     * Builds the forecast for a goal.
     *
     * @param goal        the goal, with its target, logged hours, deadline and status
     * @param recentHours hours logged on this goal during the last {@code windowDays} days
     * @param windowDays  length of the window used to measure the pace, usually 7
     * @param today       the current date (passed in so tests can fix the date)
     * @return the forecast with a risk level and a short message for the UI
     */
    public static PaceForecast forGoal(Goal goal, double recentHours, int windowDays, LocalDate today) {
        double remaining = Math.max(0, goal.getTargetHours() - goal.getLoggedHours());
        double pace = windowDays > 0 ? Math.max(0, recentHours) / windowDays : 0;

        if (goal.getStatus() == GoalStatus.COMPLETED || remaining == 0) {
            return new PaceForecast(Risk.DONE, pace, 0, null, "Target reached");
        }
        if (goal.getDeadline().isBefore(today)) {
            return new PaceForecast(Risk.MISSED, pace, 0, null,
                    "Deadline passed with " + formatHours(remaining) + " left");
        }

        // Days left including today, so a goal due today still has one day to work with
        long daysLeft = ChronoUnit.DAYS.between(today, goal.getDeadline()) + 1;
        double required = remaining / daysLeft;

        if (pace == 0) {
            return new PaceForecast(Risk.BEHIND, 0, required, null,
                    "No time logged in the last " + windowDays + " days. Needs "
                            + formatHours(required) + " a day to finish on time");
        }

        // Whole days needed at the current pace; today counts as the first of them
        long daysNeeded = (long) Math.ceil(remaining / pace);
        LocalDate finish = today.plusDays(daysNeeded - 1);
        String paceText = "needs " + formatHours(required) + " a day, you average " + formatHours(pace);

        if (!finish.isAfter(goal.getDeadline())) {
            return new PaceForecast(Risk.ON_TRACK, pace, required, finish,
                    "On track to finish by " + finish.format(DAY) + " (" + paceText + ")");
        }
        if (pace >= required * AT_RISK_RATIO) {
            return new PaceForecast(Risk.AT_RISK, pace, required, finish,
                    "Slightly behind: " + paceText);
        }
        return new PaceForecast(Risk.BEHIND, pace, required, finish,
                "At this pace it finishes on " + finish.format(DAY) + ", after the deadline (" + paceText + ")");
    }

    /** Formats hours for display, using minutes below one hour, e.g. "1.5 h" or "20 min". */
    static String formatHours(double hours) {
        if (hours < 1) {
            return Math.max(1, Math.round(hours * 60)) + " min";
        }
        return String.format("%.1f h", hours);
    }

    public Risk getRisk() { return risk; }
    public double getPacePerDay() { return pacePerDay; }
    public double getRequiredPerDay() { return requiredPerDay; }
    public LocalDate getProjectedFinish() { return projectedFinish; }
    public String getMessage() { return message; }

    /** @return the badge text shown in the UI, e.g. "On track" */
    public String getLabel() {
        switch (risk) {
            case ON_TRACK: return "On track";
            case AT_RISK: return "At risk";
            case BEHIND: return "Behind";
            case DONE: return "Done";
            default: return "Missed";
        }
    }

    /** @return the CSS class suffix for the badge colour, e.g. "on-track" */
    public String getCssClass() {
        return risk.name().toLowerCase().replace('_', '-');
    }
}
