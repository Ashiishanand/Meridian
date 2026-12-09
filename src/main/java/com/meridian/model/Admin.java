package com.meridian.model;

/** An administrator. Admins manage goal types and user accounts and see usage statistics. */
public class Admin extends User {

    public Admin(int id, String name, String email, String passwordHash) {
        super(id, name, email, passwordHash, Role.ADMIN);
    }

    // Admins always start on the usage overview
    @Override
    public String getDashboardPath() {
        return "/admin/dashboard";
    }

    @Override
    public String getRoleLabel() {
        return "Admin";
    }
}
