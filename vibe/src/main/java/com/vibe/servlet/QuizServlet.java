package com.vibe.servlet;

import com.vibe.dao.QuizDAO;
import com.vibe.dao.UserDAO;
import com.vibe.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;
import java.util.*;

/**
 * GET  /quiz  → Show the quiz page
 * POST /quiz  → Submit answers, calculate personality, redirect to dashboard
 */
@WebServlet("/quiz")
public class QuizServlet extends HttpServlet {

    private final QuizDAO quizDAO = new QuizDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Must be logged in
        User user = (User) req.getSession(false) != null
                ? (User) req.getSession(false).getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        // If quiz already done, go to dashboard
        if (user.isQuizCompleted()) {
            resp.sendRedirect(req.getContextPath() + "/dashboard");
            return;
        }

        try {
            List<QuizDAO.QuizQuestion> questions = quizDAO.loadAllQuestions();
            req.setAttribute("questions", questions);
            req.setAttribute("user", user);
            req.getRequestDispatcher("/WEB-INF/views/quiz.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Failed to load quiz", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        User user = (User) req.getSession(false) != null
                ? (User) req.getSession(false).getAttribute("user") : null;
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/auth/login");
            return;
        }

        // Parse answers: form fields are named "q_{questionId}" with value = optionId
        Map<Integer, Integer> answers = new HashMap<>();
        Enumeration<String> paramNames = req.getParameterNames();
        while (paramNames.hasMoreElements()) {
            String name = paramNames.nextElement();
            if (name.startsWith("q_")) {
                try {
                    int questionId = Integer.parseInt(name.substring(2));
                    int optionId = Integer.parseInt(req.getParameter(name));
                    answers.put(questionId, optionId);
                } catch (NumberFormatException ignored) {}
            }
        }

        if (answers.size() < 10) {
            req.setAttribute("error", "Please answer all questions before submitting.");
            doGet(req, resp);
            return;
        }

        try {
            User.PersonalityType result = quizDAO.saveAnswersAndCalculate(user.getId(), answers);
            userDAO.savePersonalityType(user.getId(), result);

            // Update session
            user.setPersonalityType(result);
            user.setQuizCompleted(true);
            req.getSession().setAttribute("user", user);

            resp.sendRedirect(req.getContextPath() + "/dashboard?welcome=true");

        } catch (SQLException e) {
            throw new ServletException("Failed to save quiz results", e);
        }
    }
}
