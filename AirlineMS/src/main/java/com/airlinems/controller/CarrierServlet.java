package com.airlinems.controller;

import com.airlinems.dao.CarrierDAO;
import com.airlinems.model.Carrier;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name="CarrierServlet", urlPatterns={"/admin/carrier", "/admin/carrier/*"})
@MultipartConfig(fileSizeThreshold = 1024*1024, maxFileSize = 10*1024*1024, maxRequestSize = 20*1024*1024)
public class CarrierServlet extends HttpServlet {

    private final CarrierDAO carrierDAO = new CarrierDAO();

    // ---------------- GET: list page ----------------
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/jsp/login.jsp");
            return;
        }

        try {
            req.setAttribute("carriers", carrierDAO.listAll());
            req.getRequestDispatcher("/jsp/carrier.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    // ---------------- POST: save / bulk / delete ----------------
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!isAdmin(req)) {
            resp.sendRedirect(req.getContextPath() + "/jsp/login.jsp");
            return;
        }

        String path = req.getPathInfo(); // may be null
        if (path == null) path = "";

        switch (path) {
            case "/save":   handleSave(req, resp);   break; // add or update
            case "/bulk":   handleBulk(req, resp);   break;
            case "/delete": handleDelete(req, resp); break;
            default:
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // ---------- Add or Update (decided by presence of carrierId) ----------
    private void handleSave(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        try {
            String idStr = trim(req.getParameter("carrierId"));
            Carrier c = new Carrier();

            if (idStr != null && !idStr.isEmpty()) {
                c.setCarrierId(Integer.parseInt(idStr));
            }

            c.setCarrierName(trim(req.getParameter("carrierName")));
            c.setDisc30(parsePct(req.getParameter("discount30Days")));
            c.setDisc60(parsePct(req.getParameter("discount60Days")));
            c.setDisc90(parsePct(req.getParameter("discount90Days")));
            c.setBulkDiscount(parsePct(req.getParameter("bulkDiscount")));
            c.setRefund2(parsePct(req.getParameter("refund2Days")));
            c.setRefund10(parsePct(req.getParameter("refund10Days")));
            c.setRefund20(parsePct(req.getParameter("refund20Days")));
            c.setSilverDisc(parsePct(req.getParameter("silverDiscount")));
            c.setGoldDisc(parsePct(req.getParameter("goldDiscount")));
            c.setPlatinumDisc(parsePct(req.getParameter("platinumDiscount")));

            validatePercent(c.getDisc30(), c.getDisc60(), c.getDisc90(), c.getBulkDiscount(),
                            c.getRefund2(), c.getRefund10(), c.getRefund20(),
                            c.getSilverDisc(), c.getGoldDisc(), c.getPlatinumDisc());

            if (c.getCarrierId() == null) {
                carrierDAO.insert(c);
                flash(req, "Carrier added successfully.");
            } else {
                carrierDAO.update(c);
                flash(req, "Carrier updated successfully.");
            }

            resp.sendRedirect(req.getContextPath() + "/admin/carrier"); // PRG
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    // ---------- Delete ----------
    private void handleDelete(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        try {
            int id = Integer.parseInt(req.getParameter("carrierId"));
            carrierDAO.delete(id);
            flash(req, "Carrier deleted successfully.");
            resp.sendRedirect(req.getContextPath() + "/admin/carrier"); // PRG
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    // ---------- Bulk upload (CSV/XLS/XLSX) ----------
    private void handleBulk(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {
        try {
            Part file = req.getPart("bulkCarriersFile");
            if (file == null || file.getSize() == 0) {
                flash(req, "No file uploaded.");
                resp.sendRedirect(req.getContextPath() + "/admin/carrier");
                return;
            }
            String name = file.getSubmittedFileName().toLowerCase();
            List<Carrier> rows;
            if (name.endsWith(".csv")) {
                rows = parseCsv(file.getInputStream());
            } else if (name.endsWith(".xlsx") || name.endsWith(".xls")) {
                rows = parseExcel(file.getInputStream(), name.endsWith(".xlsx"));
            } else {
                throw new IllegalArgumentException("Unsupported file type. Use CSV or Excel.");
            }
            // validate ranges
            for (Carrier c : rows) {
                validatePercent(c.getDisc30(), c.getDisc60(), c.getDisc90(), c.getBulkDiscount(),
                                c.getRefund2(), c.getRefund10(), c.getRefund20(),
                                c.getSilverDisc(), c.getGoldDisc(), c.getPlatinumDisc());
            }
            carrierDAO.bulkInsert(rows);
            flash(req, "Bulk upload completed successfully.");
            resp.sendRedirect(req.getContextPath() + "/admin/carrier");
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    // ================= Helpers =================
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

    /** Parse percent from string allowing decimals; rounds to nearest int. */
    private static int parsePct(String s) {
        if (s == null || s.isBlank()) return 0;
        double d = Double.parseDouble(s.trim());
        return (int)Math.round(d);
    }

    private void validatePercent(Integer... vals) {
        for (Integer v : vals) {
            if (v == null || v < 0 || v > 100)
                throw new IllegalArgumentException("Percentage out of range (0-100).");
        }
    }

    private void flash(HttpServletRequest req, String msg) {
        req.getSession(true).setAttribute("flash_success", msg);
    }

    // -------- CSV parser (round decimals) --------
    private List<Carrier> parseCsv(InputStream in) throws IOException {
        List<Carrier> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String header = br.readLine(); // header row
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] t = line.split(",", -1);
                // Expected order: name, disc30, disc60, disc90, bulk, refund2, refund10, refund20, silver, gold, platinum
                Carrier c = new Carrier();
                c.setCarrierName(get(t,0));
                c.setDisc30(parsePct(get(t,1)));
                c.setDisc60(parsePct(get(t,2)));
                c.setDisc90(parsePct(get(t,3)));
                c.setBulkDiscount(parsePct(get(t,4)));
                c.setRefund2(parsePct(get(t,5)));
                c.setRefund10(parsePct(get(t,6)));
                c.setRefund20(parsePct(get(t,7)));
                c.setSilverDisc(parsePct(get(t,8)));
                c.setGoldDisc(parsePct(get(t,9)));
                c.setPlatinumDisc(parsePct(get(t,10)));
                list.add(c);
            }
        }
        return list;
    }
    private String get(String[] arr, int idx) { return (idx < arr.length) ? arr[idx].trim() : ""; }

    // -------- Excel parser (Apache POI) with rounding --------
    private List<Carrier> parseExcel(InputStream in, boolean xlsx) throws Exception {
        List<Carrier> list = new ArrayList<>();
        if (xlsx) {
            try (org.apache.poi.xssf.usermodel.XSSFWorkbook wb = new org.apache.poi.xssf.usermodel.XSSFWorkbook(in)) {
                org.apache.poi.ss.usermodel.Sheet sheet = wb.getSheetAt(0);
                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    org.apache.poi.ss.usermodel.Row row = sheet.getRow(r);
                    if (row == null) continue;
                    list.add(rowToCarrier(row));
                }
            }
        } else {
            try (org.apache.poi.hssf.usermodel.HSSFWorkbook wb = new org.apache.poi.hssf.usermodel.HSSFWorkbook(in)) {
                org.apache.poi.ss.usermodel.Sheet sheet = wb.getSheetAt(0);
                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    org.apache.poi.ss.usermodel.Row row = sheet.getRow(r);
                    if (row == null) continue;
                    list.add(rowToCarrier(row));
                }
            }
        }
        return list;
    }

    private Carrier rowToCarrier(org.apache.poi.ss.usermodel.Row row) {
        Carrier c = new Carrier();
        c.setCarrierName(str(row,0));
        c.setDisc30(intCellRounded(row,1));
        c.setDisc60(intCellRounded(row,2));
        c.setDisc90(intCellRounded(row,3));
        c.setBulkDiscount(intCellRounded(row,4));
        c.setRefund2(intCellRounded(row,5));
        c.setRefund10(intCellRounded(row,6));
        c.setRefund20(intCellRounded(row,7));
        c.setSilverDisc(intCellRounded(row,8));
        c.setGoldDisc(intCellRounded(row,9));
        c.setPlatinumDisc(intCellRounded(row,10));
        return c;
    }

    private String str(org.apache.poi.ss.usermodel.Row row, int cidx) {
        org.apache.poi.ss.usermodel.Cell c = row.getCell(cidx);
        if (c == null) return "";
        c.setCellType(org.apache.poi.ss.usermodel.CellType.STRING);
        return c.getStringCellValue().trim();
    }

    /** Read a numeric/string cell and return rounded int (handles decimals). */
    private int intCellRounded(org.apache.poi.ss.usermodel.Row row, int cidx) {
        org.apache.poi.ss.usermodel.Cell c = row.getCell(cidx);
        if (c == null) return 0;
        switch (c.getCellType()) {
            case NUMERIC:
                return (int)Math.round(c.getNumericCellValue());
            case STRING:
                String s = c.getStringCellValue().trim();
                if (s.isEmpty()) return 0;
                try { return (int)Math.round(Double.parseDouble(s)); }
                catch (NumberFormatException e) { return 0; }
            default:
                return 0;
        }
    }
}
