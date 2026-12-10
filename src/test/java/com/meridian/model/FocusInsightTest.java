package com.meridian.model;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests for the best focus hours insight. */
class FocusInsightTest {

    private static TimeEntry entry(int day, int startHour, int startMin, int endHour, int endMin) {
        TimeEntry e = new TimeEntry();
        e.setStartTime(LocalDateTime.of(2026, 12, day, startHour, startMin));
        e.setEndTime(LocalDateTime.of(2026, 12, day, endHour, endMin));
        return e;
    }

    @Test
    void entryCrossingAnHourIsSplitBetweenBothHours() {
        long[] byHour = new long[24];
        long added = FocusInsight.addMinutes(byHour,
                LocalDateTime.of(2026, 12, 1, 9, 40), LocalDateTime.of(2026, 12, 1, 10, 20));
        assertEquals(40, added);
        assertEquals(20, byHour[9]);
        assertEquals(20, byHour[10]);
    }

    @Test
    void bestWindowIsWhereMostTimeWasLogged() {
        List<TimeEntry> entries = new ArrayList<>();
        entries.add(entry(1, 19, 0, 20, 30));  // evening, 90 min
        entries.add(entry(2, 19, 30, 21, 0));  // evening, 90 min
        entries.add(entry(3, 8, 0, 8, 45));    // morning, 45 min
        FocusInsight insight = FocusInsight.from(entries);
        assertTrue(insight.hasEnoughData());
        assertEquals(19, insight.getBestStartHour());
        assertEquals("7 PM - 9 PM", insight.getBestWindowText());
        assertEquals(80, insight.getBestWindowShare()); // 180 of 225 minutes
    }

    @Test
    void windowCanWrapPastMidnight() {
        List<TimeEntry> entries = new ArrayList<>();
        entries.add(entry(1, 23, 0, 23, 59));
        entries.add(entry(2, 0, 0, 0, 50));
        FocusInsight insight = FocusInsight.from(entries);
        assertEquals(23, insight.getBestStartHour());
        assertEquals("11 PM - 1 AM", insight.getBestWindowText());
    }

    @Test
    void tooLittleDataGivesNoSuggestion() {
        FocusInsight insight = FocusInsight.from(List.of(entry(1, 10, 0, 10, 30)));
        assertFalse(insight.hasEnoughData());
        assertFalse(FocusInsight.from(List.of()).hasEnoughData());
    }

    @Test
    void hourLabelsUseTwelveHourClock() {
        assertEquals("12 AM", FocusInsight.hourLabel(0));
        assertEquals("12 PM", FocusInsight.hourLabel(12));
        assertEquals("7 PM", FocusInsight.hourLabel(19));
        assertArrayEquals(new long[24], FocusInsight.from(List.of()).getMinutesByHour());
    }
}
