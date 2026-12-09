package com.meridian.model;

/** A normal user who sets goals, logs time and tracks progress. */
public class RegularUser extends User {

    public RegularUser(int id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash, Role.USER);
    }

    // Regular users start on their progress dashboard
    @Override
    public String getDashboardPath() {
        return "/user/dashboard";
    }

    @Override
    public String getRoleLabel() {
        return "User";
    }
}
