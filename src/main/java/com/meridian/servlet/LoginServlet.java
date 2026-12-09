package com.meridian.servlet;

import com.meridian.dao.UsageDAO;
import com.meridian.dao.UserDAO;
import com.meridian.exception.DataAccessException;
import com.meridian.model.User;
import com.meridian.util.PasswordUtil;
import com.meridian.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Optional;

/**
 * Handles the login page.
 * GET shows the form (or redirects if already logged in); POST checks the credentials
 * and starts a session.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final UsageDAO usageDAO = new UsageDAO();

    // Already logged in? Skip the form and go straight to the dashboard
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("currentUser") instanceof User u) {
            resp.sendRedirect(req.getContextPath() + u.getDashboardPath());
            return;
        }
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    /**
     * Checks the email and password. On success a fresh session is created and the user
     * is sent to the dashboard for their role.
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        if (ValidationUtil.isBlank(email) || ValidationUtil.isBlank(password)) {
            fail(req, resp, email, "Please enter both email and password.");
            return;
        }

        try {
            Optional<User> found = userDAO.findByEmail(email);
            // Same message for unknown email and wrong password, so emails cannot be guessed
            if (found.isEmpty() || !PasswordUtil.matches(password, found.get().getPasswordHash())) {
                fail(req, resp, email, "Invalid email or password.");
                return;
            }
            User user = found.get();
            if (!user.isActive()) {
                fail(req, resp, email, "This account has been deactivated. Contact the admin.");
                return;
            }
            // Replace any old session to prevent session fixation
            HttpSession old = req.getSession(false);
            if (old != null) {
                old.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute("currentUser", user);
            // Log out automatically after 30 minutes of inactivity
            session.setMaxInactiveInterval(30 * 60);

            userDAO.updateLastLogin(user.getId());
            usageDAO.log(user.getId(), "LOGIN");
            resp.sendRedirect(req.getContextPath() + user.getDashboardPath());

        } catch (DataAccessException e) {
            log("Login failed due to database error", e);
            fail(req, resp, email, "Server problem. Please try again shortly.");
        }
    }

    /** Shows the login form again with an error and the email the user typed. */
    private void fail(HttpServletRequest req, HttpServletResponse resp, String email, String msg)
            throws ServletException, IOException {
        req.setAttribute("error", msg);
        req.setAttribute("email", email);
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }
}
