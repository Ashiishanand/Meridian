package com.meridian.task;

import com.meridian.dao.GoalDAO;
import jakarta.servlet.ServletContext;

/**
 * Background job that marks goals as OVERDUE once their deadline has passed.
 * Scheduled by AppInitListener to run every 10 minutes.
 */
public class DeadlineChecker implements Runnable {

    private final ServletContext context;
    private final GoalDAO goalDAO = new GoalDAO();

    public DeadlineChecker(ServletContext context) {
        this.context = context;
    }

    /** Runs one check. Errors are logged so a failed run does not stop future runs. */
    @Override
    public void run() {
        try {
            int updated = goalDAO.markOverdueGoals();
            if (updated > 0) {
                context.log(updated + " goal(s) marked as overdue");
            }
        } catch (RuntimeException e) {
            context.log("Deadline check failed", e);
        }
    }
}
