package com.meridian.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Tests for the deadline risk forecast. A fixed "today" keeps the results stable. */
class PaceForecastTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 9);

    private Goal goal(double target, double logged, int daysUntilDeadline, GoalStatus status) {
        Goal goal = new Goal();
        goal.setTargetHours(target);
        goal.setLoggedHours(logged);
        goal.setDeadline(TODAY.plusDays(daysUntilDeadline));
        goal.setStatus(status);
        return goal;
    }

    @Test
    void goalFinishingBeforeDeadlineIsOnTrack() {
        // 10 h left, 9 days left including today; 14 h in the last week = 2 h a day -> 5 days
        PaceForecast f = PaceForecast.forGoal(goal(20, 10, 8, GoalStatus.ACTIVE), 14, 7, TODAY);
        assertEquals(PaceForecast.Risk.ON_TRACK, f.getRisk());
        assertEquals(TODAY.plusDays(4), f.getProjectedFinish());
        assertEquals(2.0, f.getPacePerDay(), 0.001);
    }

    @Test
    void slightlySlowPaceIsAtRisk() {
        // 10 h left over 5 days needs 2 h a day; 1.6 h a day is 80% of that
        PaceForecast f = PaceForecast.forGoal(goal(20, 10, 4, GoalStatus.ACTIVE), 11.2, 7, TODAY);
        assertEquals(PaceForecast.Risk.AT_RISK, f.getRisk());
        assertEquals(2.0, f.getRequiredPerDay(), 0.001);
    }

    @Test
    void muchSlowerPaceIsBehind() {
        // needs 2 h a day but only 0.5 h a day recently
        PaceForecast f = PaceForecast.forGoal(goal(20, 10, 4, GoalStatus.ACTIVE), 3.5, 7, TODAY);
        assertEquals(PaceForecast.Risk.BEHIND, f.getRisk());
        assertTrue(f.getProjectedFinish().isAfter(TODAY.plusDays(4)));
    }

    @Test
    void noRecentWorkIsBehindWithNoFinishDate() {
        PaceForecast f = PaceForecast.forGoal(goal(10, 2, 3, GoalStatus.ACTIVE), 0, 7, TODAY);
        assertEquals(PaceForecast.Risk.BEHIND, f.getRisk());
        assertNull(f.getProjectedFinish());
        assertEquals(2.0, f.getRequiredPerDay(), 0.001);
    }

    @Test
    void completedGoalIsDone() {
        PaceForecast f = PaceForecast.forGoal(goal(5, 5, 3, GoalStatus.COMPLETED), 0, 7, TODAY);
        assertEquals(PaceForecast.Risk.DONE, f.getRisk());
        assertEquals("done", f.getCssClass());
    }

    @Test
    void passedDeadlineIsMissed() {
        PaceForecast f = PaceForecast.forGoal(goal(5, 2, -1, GoalStatus.OVERDUE), 1, 7, TODAY);
        assertEquals(PaceForecast.Risk.MISSED, f.getRisk());
        assertEquals("Deadline passed with 3.0 h left", f.getMessage());
    }

    @Test
    void goalDueTodayStillCountsTodayAsAWorkingDay() {
        // 1 h left, due today, averaging 1 h a day -> finishes today
        PaceForecast f = PaceForecast.forGoal(goal(5, 4, 0, GoalStatus.ACTIVE), 7, 7, TODAY);
        assertEquals(PaceForecast.Risk.ON_TRACK, f.getRisk());
        assertEquals(TODAY, f.getProjectedFinish());
    }

    @Test
    void smallAmountsAreShownInMinutes() {
        assertEquals("30 min", PaceForecast.formatHours(0.5));
        assertEquals("1.5 h", PaceForecast.formatHours(1.5));
        assertEquals("On track", PaceForecast.forGoal(goal(20, 10, 8, GoalStatus.ACTIVE), 14, 7, TODAY).getLabel());
    }
}
