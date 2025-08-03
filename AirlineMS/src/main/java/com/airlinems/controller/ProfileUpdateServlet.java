package com.airlinems.controller;

import com.airlinems.dao.UserDAO;
import com.airlinems.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Date;

@WebServlet(name="ProfileUpdateServlet", urlPatterns={"/customer/profile/update"})
public class ProfileUpdateServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            resp.sendRedirect(req.getContextPath() + "/jsp/login.jsp");
            return;
        }

        User current = (User) session.getAttribute("user");

        // Validate the user id posted
        int userId = Integer.parseInt(req.getParameter("userId"));
        if (current.getUserId() == null || current.getUserId() != userId) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Read parameters (some fields may be omitted in the form)
        String userName = trim(req.getParameter("userName"));
        String phoneStr = trim(req.getParameter("phone"));
        String address1 = trim(req.getParameter("address1"));
        String address2 = trim(req.getParameter("address2")); // may come as hidden
        String city     = trim(req.getParameter("city"));     // may come as hidden
        String state    = trim(req.getParameter("state"));    // may come as hidden
        String country  = trim(req.getParameter("country"));  // may come as hidden
        String zipStr   = trim(req.getParameter("zipCode"));  // may come as hidden
        String dobStr   = trim(req.getParameter("dob"));

        // Password fields (optional)
        String newPassword = trim(req.getParameter("newPassword"));
        String confirm     = trim(req.getParameter("confirmPassword"));

        // Basic server-side validation for password when provided
        if (newPassword != null && !newPassword.isEmpty()) {
            if (newPassword.length() < 6) {
                session.setAttribute("flash_msg", "Password must be at least 6 characters.");
                resp.sendRedirect(req.getContextPath() + "/customer/profile");
                return;
            }
            if (!newPassword.equals(confirm)) {
                session.setAttribute("flash_msg", "Password and Confirm Password do not match.");
                resp.sendRedirect(req.getContextPath() + "/customer/profile");
                return;
            }
        }

        // Build updated user; default to current values when param is missing/blank
        User u = new User();
        u.setUserId(userId);
        u.setUserName(isBlank(userName) ? current.getUserName() : userName);

        Long phone = parseLongOrNull(phoneStr);
        u.setPhone(phone != null ? phone : current.getPhone());

        u.setAddress1(isBlank(address1) ? current.getAddress1() : address1);
        u.setAddress2(isBlank(address2) ? current.getAddress2() : address2);
        u.setCity(isBlank(city) ? current.getCity() : city);
        u.setState(isBlank(state) ? current.getState() : state);
        u.setCountry(isBlank(country) ? current.getCountry() : country);

        Integer zip = parseIntOrNull(zipStr);
        u.setZipCode(zip != null ? zip : current.getZipCode());

        Date dob = (!isBlank(dobStr)) ? Date.valueOf(dobStr) : current.getDob();
        u.setDob(dob);

        // Only update password if provided
        if (!isBlank(newPassword)) {
            u.setPassword(newPassword); // TODO: hash with BCrypt in production
        }

        try {
            userDAO.updateProfile(u); // conditionally updates password

            // refresh session with latest view
            User fresh = userDAO.findById(userId);
            session.setAttribute("user", fresh);

            // Toast
            session.setAttribute("flash_showToast", true);
            session.setAttribute("flash_toastText", "Profile updated successfully.");

            resp.sendRedirect(req.getContextPath() + "/jsp/profile.jsp");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private static String trim(String s){ return s == null ? null : s.trim(); }
    private static boolean isBlank(String s){ return s == null || s.trim().isEmpty(); }
    private static Integer parseIntOrNull(String s){ try { return (s==null||s.isEmpty())? null : Integer.valueOf(s); } catch(Exception e){ return null; } }
    private static Long parseLongOrNull(String s){ try { return (s==null||s.isEmpty())? null : Long.valueOf(s); } catch(Exception e){ return null; } }
}
