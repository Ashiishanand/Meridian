package com.meridian.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * "Best focus hours" insight.
 *
 * Splits every time entry the user has logged into the hours of the day it covers,
 * then finds the two-hour window in which the user has done the most work. The dashboard
 * shows it as a tip such as "You focus best between 7 PM and 9 PM", so the user knows
 * when to plan their next session.
 *
 * The calculation is pure Java with no database access, so it is fully unit tested.
 */
public final class FocusInsight {

    /** Length of the suggested focus window, in hours. */
    static final int WINDOW_HOURS = 2;

    /** Below this much logged time there is not enough data for a useful suggestion. */
    static final long MIN_TOTAL_MINUTES = 60;

    private final long[] minutesByHour;
    private final long totalMinutes;
    private final int bestStartHour;
    private final long bestWindowMinutes;

    private FocusInsight(long[] minutesByHour, long totalMinutes, int bestStartHour, long bestWindowMinutes) {
        this.minutesByHour = minutesByHour;
        this.totalMinutes = totalMinutes;
        this.bestStartHour = bestStartHour;
        this.bestWindowMinutes = bestWindowMinutes;
    }

    /**
     * Analyses the user's time entries.
     *
     * @param entries all time entries of one user
     * @return the insight; check {@link #hasEnoughData()} before showing a suggestion
     */
    public static FocusInsight from(List<TimeEntry> entries) {
        long[] byHour = new long[24];
        long total = 0;
        for (TimeEntry entry : entries) {
            total += addMinutes(byHour, entry.getStartTime(), entry.getEndTime());
        }

        // Slide a two-hour window over the day; it may wrap past midnight (e.g. 11 PM to 1 AM).
        // On a tie the earlier window wins.
        int bestStart = 0;
        long bestMinutes = -1;
        for (int start = 0; start < 24; start++) {
            long sum = 0;
            for (int i = 0; i < WINDOW_HOURS; i++) {
                sum += byHour[(start + i) % 24];
            }
            if (sum > bestMinutes) {
                bestMinutes = sum;
                bestStart = start;
            }
        }
        return new FocusInsight(byHour, total, bestStart, bestMinutes);
    }

    /**
     * Adds the minutes between start and end to the right hour buckets, splitting an entry
     * that crosses an hour boundary (09:40 to 10:20 gives 20 minutes to 9 AM and 20 to 10 AM).
     *
     * @return the number of minutes added
     */
    static long addMinutes(long[] byHour, LocalDateTime start, LocalDateTime end) {
        long added = 0;
        LocalDateTime cursor = start;
        while (cursor.isBefore(end)) {
            LocalDateTime nextHour = cursor.withMinute(0).withSecond(0).withNano(0).plusHours(1);
            LocalDateTime sliceEnd = nextHour.isBefore(end) ? nextHour : end;
            long minutes = Duration.between(cursor, sliceEnd).toMinutes();
            byHour[cursor.getHour()] += minutes;
            added += minutes;
            cursor = sliceEnd;
        }
        return added;
    }

    /** Formats an hour of the day as text, e.g. 0 gives "12 AM" and 19 gives "7 PM". */
    public static String hourLabel(int hour) {
        int h = hour % 24;
        int twelve = h % 12 == 0 ? 12 : h % 12;
        return twelve + (h < 12 ? " AM" : " PM");
    }

    /** @return true once the user has logged enough time for a meaningful suggestion */
    public boolean hasEnoughData() {
        return totalMinutes >= MIN_TOTAL_MINUTES;
    }

    /** @return the first hour (0 to 23) of the best two-hour window */
    public int getBestStartHour() { return bestStartHour; }

    /** @return the best window as text, e.g. "7 PM - 9 PM" */
    public String getBestWindowText() {
        return hourLabel(bestStartHour) + " - " + hourLabel(bestStartHour + WINDOW_HOURS);
    }

    /** @return the share of all logged time that falls inside the best window, 0 to 100 */
    public int getBestWindowShare() {
        return totalMinutes == 0 ? 0 : (int) Math.round(bestWindowMinutes * 100.0 / totalMinutes);
    }

    /** @return minutes logged in each hour of the day, index 0 is midnight to 1 AM */
    public long[] getMinutesByHour() { return minutesByHour.clone(); }

    /** @return total minutes analysed */
    public long getTotalMinutes() { return totalMinutes; }
}
