package com.airlinems.dao;

import com.airlinems.model.User;
import java.sql.*;

public class UserDAO extends BaseDAO {

    public User findById(int userId) throws SQLException {
        final String sql = "SELECT * FROM `User` WHERE `UserID`=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public void updateProfile(User u) throws SQLException {
        final boolean updatePassword = (u.getPassword() != null && !u.getPassword().isEmpty());

        final String sql =
            "UPDATE `User` SET `UserName`=?, `Phone`=?, `Address1`=?, `Address2`=?," +
            " `City`=?, `State`=?, `Country`=?, `ZipCode`=?, `DOB`=?" +
            (updatePassword ? ", `Password`=?" : "") +
            " WHERE `UserID`=?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int idx = 1;

            // UserName
            ps.setString(idx++, u.getUserName());

            // Phone
            if (u.getPhone() != null) ps.setLong(idx++, u.getPhone());
            else ps.setNull(idx++, Types.BIGINT);

            // Address1, Address2, City, State, Country
            ps.setString(idx++, u.getAddress1());
            ps.setString(idx++, u.getAddress2());
            ps.setString(idx++, u.getCity());
            ps.setString(idx++, u.getState());
            ps.setString(idx++, u.getCountry());

            // ZipCode
            if (u.getZipCode() != null) ps.setInt(idx++, u.getZipCode());
            else ps.setNull(idx++, Types.INTEGER);

            // DOB
            if (u.getDob() != null) ps.setDate(idx++, u.getDob());
            else ps.setNull(idx++, Types.DATE);

            // Password (optional)
            if (updatePassword) {
                ps.setString(idx++, u.getPassword()); // TODO: store BCrypt hash
            }

            // UserID
            ps.setInt(idx, u.getUserId());

            int updated = ps.executeUpdate();
            // Optional debug:
            // System.out.println("updateProfile: rows updated = " + updated);
        }
    }

    public User findByUserOrEmailAndPassword(String userIdOrEmailOrUsername, String password) throws SQLException {
        String in = userIdOrEmailOrUsername == null ? "" : userIdOrEmailOrUsername.trim();
        boolean isNumeric = !in.isEmpty() && in.matches("^\\d+$");
        boolean isEmail   = !in.isEmpty() && in.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

        String sql = isNumeric
                ? "SELECT * FROM `User` WHERE `UserID`=? AND `Password`=?"
                : (isEmail
                    ? "SELECT * FROM `User` WHERE `EmailId`=? AND `Password`=?"
                    : "SELECT * FROM `User` WHERE `UserName`=? AND `Password`=?");

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (isNumeric) {
                ps.setInt(1, Integer.parseInt(in));
            } else {
                ps.setString(1, in);
            }
            ps.setString(2, password); // TODO: replace with BCrypt verification
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public boolean emailExists(String email) throws SQLException {
        final String sql = "SELECT 1 FROM `User` WHERE `EmailId`=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void createCustomer(User u) throws SQLException {
        final String sql =
          "INSERT INTO `User` (`UserName`,`Password`,`Role`,`CustomerCategory`,`Phone`,`EmailId`,`Address1`,`Address2`,`City`,`State`,`Country`,`ZipCode`,`DOB`) " +
          "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, u.getUserName());
            ps.setString(2, u.getPassword());
            ps.setString(3, "Customer");
            ps.setString(4, "Silver");
            if (u.getPhone()!=null) ps.setLong(5, u.getPhone()); else ps.setNull(5, Types.BIGINT);
            ps.setString(6, u.getEmailId());
            ps.setString(7, u.getAddress1());
            ps.setString(8, u.getAddress2());
            ps.setString(9, u.getCity());
            ps.setString(10, u.getState());
            ps.setString(11, u.getCountry());
            if (u.getZipCode()!=null) ps.setInt(12, u.getZipCode()); else ps.setNull(12, Types.INTEGER);
            if (u.getDob()!=null) ps.setDate(13, u.getDob()); else ps.setNull(13, Types.DATE);

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) u.setUserId(keys.getInt(1));
            }
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserId(rs.getInt("UserID"));
        u.setUserName(rs.getString("UserName"));
        u.setPassword(rs.getString("Password"));
        u.setRole(rs.getString("Role"));
        u.setCustomerCategory(rs.getString("CustomerCategory"));
        long phone = rs.getLong("Phone"); if (!rs.wasNull()) u.setPhone(phone);
        u.setEmailId(rs.getString("EmailId"));
        u.setAddress1(rs.getString("Address1"));
        u.setAddress2(rs.getString("Address2"));
        u.setCity(rs.getString("City"));
        u.setState(rs.getString("State"));
        u.setCountry(rs.getString("Country"));
        int zip = rs.getInt("ZipCode"); if (!rs.wasNull()) u.setZipCode(zip);
        u.setDob(rs.getDate("DOB"));
        return u;
    }
}
