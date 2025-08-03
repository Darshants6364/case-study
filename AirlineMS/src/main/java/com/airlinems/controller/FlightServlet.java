
package com.airlinems.controller;

import com.airlinems.dao.CarrierDAO;
import com.airlinems.dao.FlightDAO;
import com.airlinems.model.Flight;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@WebServlet(name = "FlightServlet", urlPatterns = {"/admin/flight", "/admin/flight/*"})
@MultipartConfig(fileSizeThreshold = 1024 * 1024, maxFileSize = 10 * 1024 * 1024, maxRequestSize = 20 * 1024 * 1024)
public class FlightServlet extends HttpServlet {

    private final FlightDAO  flightDAO  = new FlightDAO();
    private final CarrierDAO carrierDAO = new CarrierDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/jsp/login.jsp");
            return;
        }
        try {
            req.setAttribute("flights", flightDAO.listAll());
            // For carrier dropdown
            req.setAttribute("carrierOptions", carrierDAO.listAll());
            req.getRequestDispatcher("/jsp/flight.jsp").forward(req, resp);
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
            case "/save":   handleSave(req, resp);   break;
            case "/bulk":   handleBulk(req, resp);   break;
            case "/delete": handleDelete(req, resp); break;
            default: resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleSave(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            String idStr = trim(req.getParameter("flightId"));
            Flight f = new Flight();
            if (idStr != null && !idStr.isEmpty()) {
                f.setFlightId(Integer.parseInt(idStr));
            }

            f.setFlightName(trim(req.getParameter("flightName")));
            f.setCarrierId(trim(req.getParameter("carrierId")));   // from <select>
            f.setOrigin(trim(req.getParameter("origin")));
            f.setDestination(trim(req.getParameter("destination")));
            f.setPrice(parseDouble(req.getParameter("price")));
            f.setEconomySeats(parseInt(req.getParameter("economySeats")));
            f.setBusinessSeats(parseInt(req.getParameter("businessSeats")));
            f.setExecutiveSeats(parseInt(req.getParameter("executiveSeats")));

            // Enforce FK: Carrier must exist
            int carrierIdInt = Integer.parseInt(f.getCarrierId());
            if (!carrierDAO.existsById(carrierIdInt)) {
                flash(req, "Invalid CarrierID: " + carrierIdInt + ". Flight was not saved.");
                resp.sendRedirect(req.getContextPath() + "/admin/flight");
                return;
            }

            validateFlight(f);

            if (f.getFlightId() == null) {
                flightDAO.insert(f);
                flash(req, "Flight added successfully.");
            } else {
                flightDAO.update(f);
                flash(req, "Flight updated successfully.");
            }
            resp.sendRedirect(req.getContextPath() + "/admin/flight");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void handleDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            int id = Integer.parseInt(req.getParameter("flightId"));
            flightDAO.delete(id);
            flash(req, "Flight deleted successfully.");
            resp.sendRedirect(req.getContextPath() + "/admin/flight");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void handleBulk(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            Part file = req.getPart("bulkFlightsFile");
            if (file == null || file.getSize() == 0) {
                flash(req, "No file uploaded.");
                resp.sendRedirect(req.getContextPath() + "/admin/flight");
                return;
            }

            String name = file.getSubmittedFileName().toLowerCase();
            List<Flight> rows;
            if (name.endsWith(".csv")) {
                rows = parseCsv(file.getInputStream());
            } else if (name.endsWith(".xlsx") || name.endsWith(".xls")) {
                rows = parseExcel(file.getInputStream(), name.endsWith(".xlsx"));
            } else {
                throw new IllegalArgumentException("Unsupported file type. Use CSV or Excel.");
            }

            // Basic validation (price/seats/origin-destination)
            for (Flight f : rows) validateFlight(f);

            // Keep only flights whose CarrierID exists in Carrier table
            Set<Integer> validCarrierIds = carrierDAO.listIds(); // implement in CarrierDAO
            List<Flight> filtered = new ArrayList<>();
            int skipped = 0;
            for (Flight f : rows) {
                try {
                    int cid = Integer.parseInt(String.valueOf(f.getCarrierId()).trim());
                    if (validCarrierIds.contains(cid)) filtered.add(f);
                    else skipped++;
                } catch (NumberFormatException nfe) {
                    skipped++;
                }
            }

            if (!filtered.isEmpty()) {
                flightDAO.bulkInsert(filtered);
            }
            flash(req, "Bulk upload completed. Added " + filtered.size() + " flights. Skipped " + skipped + " due to invalid CarrierID.");
            resp.sendRedirect(req.getContextPath() + "/admin/flight");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    // ---------- Validation ----------
    private void validateFlight(Flight f) {
        if (f.getFlightName() == null || f.getFlightName().isBlank())
            throw new IllegalArgumentException("Flight name is required.");
        if (f.getCarrierId() == null || f.getCarrierId().isBlank())
            throw new IllegalArgumentException("Carrier is required.");
        if (f.getOrigin() == null || f.getOrigin().isBlank())
            throw new IllegalArgumentException("Origin is required.");
        if (f.getDestination() == null || f.getDestination().isBlank())
            throw new IllegalArgumentException("Destination is required.");
        if (f.getOrigin().equalsIgnoreCase(f.getDestination()))
            throw new IllegalArgumentException("Origin and Destination must be different.");
        if (f.getPrice() == null || f.getPrice() <= 0)
            throw new IllegalArgumentException("Price must be positive.");
        if (f.getEconomySeats() == null || f.getBusinessSeats() == null || f.getExecutiveSeats() == null
                || f.getEconomySeats() < 0 || f.getBusinessSeats() < 0 || f.getExecutiveSeats() < 0)
            throw new IllegalArgumentException("Seat counts cannot be negative.");
    }

    // ---------- File parsing (no departure/arrival) ----------
    private List<Flight> parseCsv(InputStream in) throws IOException {
        List<Flight> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String header = br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] t = line.split(",", -1);
                Flight f = new Flight();
                f.setFlightName(get(t, 0));
                f.setCarrierId(get(t, 1)); // must match existing CarrierID
                f.setOrigin(get(t, 2));
                f.setDestination(get(t, 3));
                f.setPrice(parseDouble(get(t, 4)));
                f.setEconomySeats(parseInt(get(t, 5)));
                f.setBusinessSeats(parseInt(get(t, 6)));
                f.setExecutiveSeats(parseInt(get(t, 7)));
                list.add(f);
            }
        }
        return list;
    }

    private List<Flight> parseExcel(InputStream in, boolean xlsx) throws Exception {
        List<Flight> list = new ArrayList<>();
        if (xlsx) {
            try (org.apache.poi.xssf.usermodel.XSSFWorkbook wb = new org.apache.poi.xssf.usermodel.XSSFWorkbook(in)) {
                org.apache.poi.ss.usermodel.Sheet sheet = wb.getSheetAt(0);
                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    org.apache.poi.ss.usermodel.Row row = sheet.getRow(r);
                    if (row == null) continue;
                    list.add(rowToFlight(row));
                }
            }
        } else {
            try (org.apache.poi.hssf.usermodel.HSSFWorkbook wb = new org.apache.poi.hssf.usermodel.HSSFWorkbook(in)) {
                org.apache.poi.ss.usermodel.Sheet sheet = wb.getSheetAt(0);
                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    org.apache.poi.ss.usermodel.Row row = sheet.getRow(r);
                    if (row == null) continue;
                    list.add(rowToFlight(row));
                }
            }
        }
        return list;
    }

    private Flight rowToFlight(org.apache.poi.ss.usermodel.Row row) {
        Flight f = new Flight();
        f.setFlightName(str(row, 0));
        f.setCarrierId(str(row, 1));
        f.setOrigin(str(row, 2));
        f.setDestination(str(row, 3));
        f.setPrice(doubleCell(row, 4));
        f.setEconomySeats(intCell(row, 5));
        f.setBusinessSeats(intCell(row, 6));
        f.setExecutiveSeats(intCell(row, 7));
        return f;
    }

    private String str(org.apache.poi.ss.usermodel.Row row, int cidx) {
        org.apache.poi.ss.usermodel.Cell c = row.getCell(cidx);
        if (c == null) return "";
        c.setCellType(org.apache.poi.ss.usermodel.CellType.STRING);
        return c.getStringCellValue().trim();
    }

    private int intCell(org.apache.poi.ss.usermodel.Row row, int cidx) {
        org.apache.poi.ss.usermodel.Cell c = row.getCell(cidx);
        if (c == null) return 0;
        if (c.getCellType() == org.apache.poi.ss.usermodel.CellType.NUMERIC) {
            return (int) Math.round(c.getNumericCellValue());
        }
        try {
            return Integer.parseInt(c.getStringCellValue().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double doubleCell(org.apache.poi.ss.usermodel.Row row, int cidx) {
        org.apache.poi.ss.usermodel.Cell c = row.getCell(cidx);
        if (c == null) return 0;
        if (c.getCellType() == org.apache.poi.ss.usermodel.CellType.NUMERIC) {
            return c.getNumericCellValue();
        }
        try {
            return Double.parseDouble(c.getStringCellValue().trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // ---------- helpers ----------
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
    private static int parseInt(String s) {
        try { return (s==null || s.isBlank()) ? 0 : Integer.parseInt(s.trim()); }
        catch (Exception e) { return 0; }
    }
    private static double parseDouble(String s) {
        try { return (s==null || s.isBlank()) ? 0d : Double.parseDouble(s.trim()); }
        catch (Exception e) { return 0d; }
    }

    private String get(String[] arr, int idx) { return (idx < arr.length) ? arr[idx].trim() : ""; }

    private void flash(HttpServletRequest req, String msg) {
        req.getSession(true).setAttribute("flash_success", msg);
    }
}

