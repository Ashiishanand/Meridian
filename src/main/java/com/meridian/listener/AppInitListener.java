package com.meridian.listener;

import com.meridian.dao.UserDAO;
import com.meridian.model.Admin;
import com.meridian.task.DeadlineChecker;
import com.meridian.util.PasswordUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Runs when the web application starts and stops.
 *
 * On start it creates the default admin account if none exists and schedules the
 * DeadlineChecker to run every 10 minutes on a background thread.
 */
@WebListener
public class AppInitListener implements ServletContextListener {

    // First-run admin login, listed in the README
    private static final String DEFAULT_ADMIN_EMAIL = "admin@meridian.com";
    private static final String DEFAULT_ADMIN_PASSWORD = "Admin@123";

    private ScheduledExecutorService scheduler;

    /** Creates the default admin and starts the deadline checker. */
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            UserDAO dao = new UserDAO();
            if (!dao.existsAdmin()) {
                Admin admin = new Admin(0, "Meridian Admin", DEFAULT_ADMIN_EMAIL,
                        PasswordUtil.hash(DEFAULT_ADMIN_PASSWORD));
                dao.create(admin);
                sce.getServletContext().log("Default admin created: " + DEFAULT_ADMIN_EMAIL);
            }
        } catch (Exception e) {
            sce.getServletContext().log("Could not initialise default admin. Is MySQL running "
                    + "and schema.sql imported?", e);
        }

        // Daemon thread so it never keeps Tomcat from shutting down
        scheduler = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "deadline-checker");
            thread.setDaemon(true);
            return thread;
        });
        scheduler.scheduleAtFixedRate(new DeadlineChecker(sce.getServletContext()), 0, 10, TimeUnit.MINUTES);
    }

    /** Stops the background thread when the application is undeployed. */
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }
}
