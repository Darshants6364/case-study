package com.airlinems.controller;

import com.airlinems.dao.UserDAO;
import com.airlinems.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet(name="ProfileServlet", urlPatterns={"/customer/profile"})
public class ProfileServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect(req.getContextPath() + "/jsp/login.jsp");
            return;
        }
        User logged = (User) session.getAttribute("user");
        try {
            User fresh = userDAO.findById(logged.getUserId());
            req.setAttribute("profile", fresh);
            req.getRequestDispatcher("/jsp/profile.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }
}
