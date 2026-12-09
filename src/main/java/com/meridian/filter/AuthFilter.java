package com.meridian.filter;

import com.meridian.model.Role;
import com.meridian.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

import java.io.IOException;

/**
 * Protects every page under /admin/* and /user/*.
 *
 * Visitors who are not logged in are sent to the login page. A user who opens
 * the other role's area is sent back to their own dashboard.
 */
@WebFilter(urlPatterns = {"/admin/*", "/user/*"})
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String ctx = request.getContextPath();
        // Stop the browser caching protected pages, so Back after logout does not show them
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        HttpSession session = request.getSession(false);
        User user = (session == null) ? null : (User) session.getAttribute("currentUser");

        if (user == null) {
            response.sendRedirect(ctx + "/login");
            return;
        }

        // Path inside the app, without the context path, e.g. /admin/users
        String path = request.getRequestURI().substring(ctx.length());
        boolean adminArea = path.startsWith("/admin/");
        if (adminArea && user.getRole() != Role.ADMIN) {
            response.sendRedirect(ctx + user.getDashboardPath());
            return;
        }
        if (!adminArea && user.getRole() == Role.ADMIN) {
            response.sendRedirect(ctx + user.getDashboardPath());
            return;
        }
        chain.doFilter(req, res);
    }
}
