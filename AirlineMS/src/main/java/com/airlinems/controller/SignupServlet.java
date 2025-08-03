package com.airlinems.controller;

import com.airlinems.dao.UserDAO;
import com.airlinems.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Date;

@WebServlet(name = "SignupServlet", urlPatterns = {"/auth/signup"})
public class SignupServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String fname   = trim(req.getParameter("fname"));
        String lname   = trim(req.getParameter("lname"));
        String dobStr  = trim(req.getParameter("dob"));
        String email   = trim(req.getParameter("email"));
        String address = trim(req.getParameter("address"));
        String contact = trim(req.getParameter("contact"));

        String tempPassword = (fname != null && fname.length() >= 4)
                ? fname.substring(0, 4) + "@123"
                : (fname == null || fname.isEmpty() ? "user@123" : fname + "@123");

        try {
            if (userDAO.emailExists(email)) {
                req.setAttribute("error", "Email already registered.");
                req.setAttribute("fname", fname);
                req.setAttribute("lname", lname);
                req.setAttribute("dob", dobStr);
                req.setAttribute("email", email);
                req.setAttribute("address", address);
                req.setAttribute("contact", contact);
                req.getRequestDispatcher("/jsp/signup.jsp").forward(req, resp);
                return;
            }

            // Use full name for UserName (NOT the email)
            String userName = ((fname != null ? fname : "").trim() + " " + (lname != null ? lname : "").trim()).trim();
            if (userName.isEmpty()) userName = "User";

            User u = new User();
            u.setUserName(userName);                    // <-- fixed
            u.setPassword(tempPassword);
            u.setEmailId(email);
            u.setAddress1(address);
            u.setPhone(parseLongOrNull(contact));
            u.setDob(dobStr != null && !dobStr.isEmpty() ? Date.valueOf(dobStr) : null);

            userDAO.createCustomer(u);

            // FLASH + Redirect to acknowledgement
            HttpSession session = req.getSession(true);
            session.setAttribute("flash_userId", u.getUserId());
            session.setAttribute("flash_tempPassword", tempPassword);
            session.setAttribute("flash_fname", fname);
            session.setAttribute("flash_lname", lname);
            session.setAttribute("flash_dob", dobStr);
            session.setAttribute("flash_email", email);
            session.setAttribute("flash_address", address);
            session.setAttribute("flash_contact", contact);
            session.setAttribute("flash_showToast", true);
            session.setAttribute("flash_toastText",
                    "Registration successful! Your Passenger ID is " + u.getUserId());

            resp.sendRedirect(req.getContextPath() + "/jsp/acknowledgement.jsp");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private static String trim(String s) { return s == null ? null : s.trim(); }
    private static Long parseLongOrNull(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return Long.parseLong(s); } catch (NumberFormatException ex) { return null; }
    }
}
