package com.airlinems.controller;

import com.airlinems.dao.CarrierDAO;
import com.airlinems.dao.FlightDAO;
import com.airlinems.dao.FlightScheduleDAO;
import com.airlinems.model.Carrier;
import com.airlinems.model.Flight;
import com.airlinems.model.FlightSchedule;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@WebServlet(name = "FlightScheduleServlet", urlPatterns = {"/admin/flightschedule", "/admin/flightschedule/*"})
@MultipartConfig
public class FlightScheduleServlet extends HttpServlet {

    private final FlightScheduleDAO scheduleDAO = new FlightScheduleDAO();
    private final FlightDAO flightDAO = new FlightDAO();
    private final CarrierDAO carrierDAO = new CarrierDAO();

    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/jsp/login.jsp");
            return;
        }
        try {
            List<FlightSchedule> schedules = scheduleDAO.listAll();
            List<Flight> flights = flightDAO.listAll();
            List<Carrier> carriers = carrierDAO.listAll();

            Map<Integer, Flight> flightMap = new HashMap<>();
            for (Flight f : flights) flightMap.put(f.getFlightId(), f);

            Map<String, String> carrierNameById = new HashMap<>();
            for (Carrier c : carriers) carrierNameById.put(String.valueOf(c.getCarrierId()), c.getCarrierName());

            req.setAttribute("schedules", schedules);
            req.setAttribute("flights", flights);
            req.setAttribute("flightMap", flightMap);
            req.setAttribute("carrierNameById", carrierNameById);

            req.getRequestDispatcher("/jsp/flightschedule.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/jsp/login.jsp");
            return;
        }
        String path = req.getPathInfo() != null ? req.getPathInfo() : "";
        switch (path) {
            case "/save":   handleSave(req, resp);   break; // insert or update
            case "/cancel": handleCancel(req, resp); break;
            default: resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleSave(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            String idStr  = trim(req.getParameter("flightScheduleId")); // hidden in form (may be null)
            String flight = trim(req.getParameter("flightId"));
            String depStr = trim(req.getParameter("dateOfTravel"));
            String arrStr = trim(req.getParameter("arrivalDate"));

            if (flight == null || flight.isEmpty() || depStr == null || depStr.isEmpty() || arrStr == null || arrStr.isEmpty()) {
                flash(req, "Flight, Date of Travel and Arrival Date are required.");
                resp.sendRedirect(req.getContextPath() + "/admin/flightschedule");
                return;
            }
            int flightId = Integer.parseInt(flight);
            LocalDateTime dep = LocalDateTime.parse(depStr, DT);
            LocalDateTime arr = LocalDateTime.parse(arrStr, DT);

            if (arr.isBefore(dep)) {
                flash(req, "Arrival Date cannot be earlier than Date of Travel.");
                resp.sendRedirect(req.getContextPath() + "/admin/flightschedule");
                return;
            }

            FlightSchedule s = new FlightSchedule();
            s.setFlightId(flightId);
            s.setDateOfTravel(dep);
            s.setArrivalDate(arr);
            s.setCancelStatus(false);

            if (idStr == null || idStr.isEmpty()) {
                scheduleDAO.insert(s);
                flash(req, "Flight schedule added successfully.");
            } else {
                s.setFlightScheduleId(Integer.parseInt(idStr));
                scheduleDAO.update(s);
                flash(req, "Flight schedule updated successfully.");
            }
            resp.sendRedirect(req.getContextPath() + "/admin/flightschedule");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void handleCancel(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            int id = Integer.parseInt(req.getParameter("flightScheduleId"));
            scheduleDAO.cancel(id);
            flash(req, "Flight schedule cancelled successfully.");
            resp.sendRedirect(req.getContextPath() + "/admin/flightschedule");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        if (s == null) return false;
        Object u = s.getAttribute("user");
        if (u == null) return false;
        try {
            String role = (String) u.getClass().getMethod("getRole").invoke(u);
            return role != null && role.equalsIgnoreCase("Admin");
        } catch (Exception e) {
            return false;
        }
    }

    private static String trim(String s) { return s == null ? null : s.trim(); }

    private void flash(HttpServletRequest req, String msg) {
        req.getSession(true).setAttribute("flash_success", msg);
    }
}
