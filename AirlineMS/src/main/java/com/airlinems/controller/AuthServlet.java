package com.airlinems.controller;

import com.airlinems.dao.UserDAO;
import com.airlinems.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet(name = "AuthServlet", urlPatterns = {"/auth/login"})
public class AuthServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");             // handle non-ASCII credentials

        String userOrEmail = trim(req.getParameter("userOrEmail"));
        String password    = trim(req.getParameter("password"));

        try {
            // ---- verify credentials ----
            User u = userDAO.findByUserOrEmailAndPassword(userOrEmail, password);

            if (u == null) {
                req.setAttribute("error", "Invalid credentials");
                req.getRequestDispatcher("/jsp/login.jsp").forward(req, resp);
                return;
            }

            // ---- create session + redirect by role ----
            HttpSession session = req.getSession(true);
            session.setAttribute("user", u);

            if ("Admin".equalsIgnoreCase(u.getRole())) {
                resp.sendRedirect(req.getContextPath() + "/jsp/AdminDashboard.jsp");
            } else {  // Customer
                resp.sendRedirect(req.getContextPath() + "/jsp/customerHome.jsp");
            }

        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    // helper
    private static String trim(String s) { return s == null ? null : s.trim(); }
}
