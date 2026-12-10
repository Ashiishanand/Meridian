package com.meridian.servlet;

import com.meridian.dao.GoalDAO;
import com.meridian.dao.GoalTypeDAO;
import com.meridian.dao.UsageDAO;
import com.meridian.exception.DataAccessException;
import com.meridian.exception.InvalidGoalException;
import com.meridian.model.Goal;
import com.meridian.model.User;
import com.meridian.service.GoalService;
import com.meridian.service.ProgressService;
import com.meridian.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/** Lets a user view, create and delete their goals. */
@WebServlet("/user/goals")
public class GoalServlet extends HttpServlet {

    private final GoalDAO goalDAO = new GoalDAO();
    private final GoalTypeDAO goalTypeDAO = new GoalTypeDAO();
    private final GoalService goalService = new GoalService();
    private final ProgressService progressService = new ProgressService();
    private final UsageDAO usageDAO = new UsageDAO();

    /** Shows the user's goals and the goal types they can choose from. */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = (User) req.getSession().getAttribute("currentUser");
        try {
            List<Goal> goals = goalDAO.findByUser(user.getId());
            // Add the deadline risk forecast shown in the Forecast column
            progressService.attachForecasts(user.getId(), goals);
            req.setAttribute("goals", goals);
            req.setAttribute("goalTypes", goalTypeDAO.findActive());
        } catch (DataAccessException e) {
            log("Could not load goals", e);
            req.setAttribute("error", "Could not load your goals.");
        }
        // Used as the minimum date in the deadline picker
        req.setAttribute("today", LocalDate.now().toString());
        req.getRequestDispatcher("/WEB-INF/views/user/goals.jsp").forward(req, resp);
    }

    /**
     * Handles the add and delete actions, then redirects back to the goals page
     * (Post/Redirect/Get, so refreshing the page does not submit the form again).
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User user = (User) req.getSession().getAttribute("currentUser");
        HttpSession session = req.getSession();
        String action = req.getParameter("action");
        try {
            if ("add".equals(action)) {
                goalService.addGoal(user.getId(), req.getParameter("typeId"), req.getParameter("name"),
                        req.getParameter("target"), req.getParameter("deadline"));
                usageDAO.log(user.getId(), "GOAL_CREATED");
                session.setAttribute("userMsg", "Goal created successfully.");
            } else if ("delete".equals(action)) {
                int id = ValidationUtil.parseId(req.getParameter("id"));
                if (id > 0 && goalDAO.delete(id, user.getId())) {
                    session.setAttribute("userMsg", "Goal deleted.");
                } else {
                    session.setAttribute("userError", "Goal not found.");
                }
            }
        } catch (InvalidGoalException e) {
            session.setAttribute("userError", e.getMessage());
        } catch (DataAccessException e) {
            log("Goal update failed", e);
            session.setAttribute("userError", "Database error. Please try again.");
        }
        resp.sendRedirect(req.getContextPath() + "/user/goals");
    }
}
