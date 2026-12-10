package com.meridian.servlet;

import com.meridian.exception.DataAccessException;
import com.meridian.model.FocusInsight;
import com.meridian.model.ProgressSummary;
import com.meridian.model.User;
import com.meridian.service.ProgressService;
import com.meridian.util.JsonUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Shows the user's progress dashboard: goal counts, streak and the weekly hours chart. */
@WebServlet("/user/dashboard")
public class UserDashboardServlet extends HttpServlet {

    private final ProgressService progressService = new ProgressService();

    /** Loads the progress summary and passes the chart data to the JSP as JSON arrays. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // AuthFilter guarantees a logged-in user here
        User user = (User) req.getSession().getAttribute("currentUser");
        try {
            ProgressSummary summary = progressService.summarize(user.getId());
            req.setAttribute("summary", summary);
            req.setAttribute("dayLabels", JsonUtil.toJsonArray(summary.getHoursPerDay().keySet()));
            req.setAttribute("dayValues", JsonUtil.toJsonArray(summary.getHoursPerDay().values()));
            // Hours worked in each hour of the day, for the best focus hours chart
            List<String> hourLabels = new ArrayList<>();
            List<Double> hourValues = new ArrayList<>();
            long[] minutes = summary.getFocusInsight().getMinutesByHour();
            for (int h = 0; h < 24; h++) {
                hourLabels.add(FocusInsight.hourLabel(h));
                hourValues.add(Math.round(minutes[h] / 6.0) / 10.0);
            }
            req.setAttribute("focusLabels", JsonUtil.toJsonArray(hourLabels));
            req.setAttribute("focusValues", JsonUtil.toJsonArray(hourValues));
        } catch (DataAccessException e) {
            log("Could not load progress summary", e);
            req.setAttribute("error", "Could not load your progress.");
        }
        req.getRequestDispatcher("/WEB-INF/views/user/dashboard.jsp").forward(req, resp);
    }
}
