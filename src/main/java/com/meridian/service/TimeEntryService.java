package com.meridian.service;

import com.meridian.dao.TimeEntryDAO;
import com.meridian.exception.InvalidTimeEntryException;
import com.meridian.util.ValidationUtil;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/** Business rules for logging time. Validates the input, then hands it to TimeEntryDAO. */
public class TimeEntryService {

    private final TimeEntryDAO timeEntryDAO = new TimeEntryDAO();

    /**
     * Validates and saves a time entry.
     *
     * Rules: a goal must be chosen, end must be after start, the entry cannot end
     * in the future, it must be shorter than 24 hours and notes are at most 255 characters.
     * The overlap check happens in the DAO, inside the transaction.
     *
     * @return true if this entry completed the goal
     * @throws InvalidTimeEntryException with a user friendly message if a rule is broken
     */
    public boolean logTime(int userId, String goalText, String startText, String endText, String notesText)
            throws InvalidTimeEntryException {
        int goalId = ValidationUtil.parseId(goalText);
        if (goalId <= 0) {
            throw new InvalidTimeEntryException("Please choose a goal.");
        }

        LocalDateTime start = parseTime(startText, "start");
        LocalDateTime end = parseTime(endText, "end");
        if (!end.isAfter(start)) {
            throw new InvalidTimeEntryException("End time must be after the start time.");
        }
        if (end.isAfter(LocalDateTime.now())) {
            throw new InvalidTimeEntryException("End time cannot be in the future.");
        }
        if (Duration.between(start, end).toHours() >= 24) {
            throw new InvalidTimeEntryException("A single entry must be shorter than 24 hours.");
        }

        String notes = notesText == null ? "" : notesText.trim();
        if (notes.length() > 255) {
            throw new InvalidTimeEntryException("Notes must be at most 255 characters.");
        }
        return timeEntryDAO.log(userId, goalId, start, end, notes);
    }

    /**
     * Parses a datetime-local value from the form (e.g. 2026-12-09T14:30).
     * @param label "start" or "end", used in the error message
     */
    private LocalDateTime parseTime(String text, String label) throws InvalidTimeEntryException {
        if (text == null || text.isBlank()) {
            throw new InvalidTimeEntryException("Please enter the " + label + " time.");
        }
        try {
            return LocalDateTime.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidTimeEntryException("The " + label + " time is not valid.");
        }
    }
}
