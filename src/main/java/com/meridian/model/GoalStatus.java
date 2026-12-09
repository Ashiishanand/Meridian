package com.meridian.model;

/**
 * Lifecycle of a goal.
 * ACTIVE: still in progress. COMPLETED: logged hours reached the target.
 * OVERDUE: deadline passed before the target was reached.
 */
public enum GoalStatus {
    ACTIVE, COMPLETED, OVERDUE
}
