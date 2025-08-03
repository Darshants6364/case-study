package com.airlinems.dao;

import com.airlinems.model.Flight;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FlightDAO extends BaseDAO {

    private Flight map(ResultSet rs) throws SQLException {
        Flight f = new Flight();
        f.setFlightId(rs.getInt("FlightID"));
        f.setFlightName(rs.getString("FlightName"));
        // CarrierID is INT in DB; model keeps it as String for UI. Read as String is fine.
        f.setCarrierId(rs.getString("CarrierID"));
        f.setOrigin(rs.getString("Origin"));
        f.setDestination(rs.getString("Destination"));
        f.setPrice(rs.getDouble("Price"));
        f.setEconomySeats(rs.getInt("EconomySeats"));
        f.setBusinessSeats(rs.getInt("BusinessSeats"));
        f.setExecutiveSeats(rs.getInt("ExecutiveSeats"));
        return f;
    }

    public List<Flight> listAll() throws SQLException {
        String sql = "SELECT * FROM Flight ORDER BY FlightID";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Flight> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public void insert(Flight f) throws SQLException {
        String sql = "INSERT INTO Flight (FlightName, CarrierID, Origin, Destination, Price, " +
                     "EconomySeats, BusinessSeats, ExecutiveSeats) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setParams(ps, f);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) f.setFlightId(keys.getInt(1));
            }
        }
    }

    public void bulkInsert(List<Flight> flights) throws SQLException {
        String sql = "INSERT INTO Flight (FlightName, CarrierID, Origin, Destination, Price, " +
                     "EconomySeats, BusinessSeats, ExecutiveSeats) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            boolean oldAutoCommit = con.getAutoCommit();
            con.setAutoCommit(false);
            try {
                for (Flight f : flights) {
                    setParams(ps, f);
                    ps.addBatch();
                }
                ps.executeBatch();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(oldAutoCommit);
            }
        }
    }

    public void update(Flight f) throws SQLException {
        String sql = "UPDATE Flight SET FlightName=?, CarrierID=?, Origin=?, Destination=?, Price=?, " +
                     "EconomySeats=?, BusinessSeats=?, ExecutiveSeats=? WHERE FlightID=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setParams(ps, f);
            ps.setInt(9, f.getFlightId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM Flight WHERE FlightID=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private void setParams(PreparedStatement ps, Flight f) throws SQLException {
        ps.setString(1, f.getFlightName());
        // CarrierID is INT in DB; the model stores it as String from UI, so convert safely.
        ps.setInt(2, Integer.parseInt(f.getCarrierId().trim()));
        ps.setString(3, f.getOrigin());
        ps.setString(4, f.getDestination());
        ps.setDouble(5, f.getPrice());
        ps.setInt(6, f.getEconomySeats());
        ps.setInt(7, f.getBusinessSeats());
        ps.setInt(8, f.getExecutiveSeats());
    }
}
