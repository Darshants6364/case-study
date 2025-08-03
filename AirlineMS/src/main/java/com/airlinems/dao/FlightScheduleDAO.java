package com.airlinems.dao;

import com.airlinems.model.FlightSchedule;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FlightScheduleDAO extends BaseDAO {

    private FlightSchedule map(ResultSet rs) throws SQLException {
        FlightSchedule s = new FlightSchedule();
        s.setFlightScheduleId(rs.getInt("FlightScheduleID"));
        s.setFlightId(rs.getInt("FlightID"));
        Timestamp dep = rs.getTimestamp("DateOfTravel");
        s.setDateOfTravel(dep != null ? dep.toLocalDateTime() : null);
        Timestamp arr = rs.getTimestamp("ArrivalDate");
        s.setArrivalDate(arr != null ? arr.toLocalDateTime() : null);
        s.setCancelStatus(rs.getBoolean("CancelStatus"));
        return s;
    }

    public List<FlightSchedule> listAll() throws SQLException {
        String sql = "SELECT * FROM FlightSchedule ORDER BY DateOfTravel DESC, FlightScheduleID DESC";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<FlightSchedule> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public void insert(FlightSchedule s) throws SQLException {
        String sql = "INSERT INTO FlightSchedule (FlightID, DateOfTravel, ArrivalDate, CancelStatus) VALUES (?, ?, ?, ?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, s.getFlightId());
            ps.setTimestamp(2, Timestamp.valueOf(s.getDateOfTravel()));
            ps.setTimestamp(3, Timestamp.valueOf(s.getArrivalDate()));
            ps.setBoolean(4, s.getCancelStatus() != null ? s.getCancelStatus() : false);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) s.setFlightScheduleId(keys.getInt(1));
            }
        }
    }

    public void update(FlightSchedule s) throws SQLException {
        String sql = "UPDATE FlightSchedule SET FlightID=?, DateOfTravel=?, ArrivalDate=?, CancelStatus=? WHERE FlightScheduleID=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, s.getFlightId());
            ps.setTimestamp(2, Timestamp.valueOf(s.getDateOfTravel()));
            ps.setTimestamp(3, Timestamp.valueOf(s.getArrivalDate()));
            ps.setBoolean(4, s.getCancelStatus() != null ? s.getCancelStatus() : false);
            ps.setInt(5, s.getFlightScheduleId());
            ps.executeUpdate();
        }
    }

    public void cancel(int scheduleId) throws SQLException {
        String sql = "UPDATE FlightSchedule SET CancelStatus = 1 WHERE FlightScheduleID = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, scheduleId);
            ps.executeUpdate();
        }
    }

    public void delete(int scheduleId) throws SQLException {
        String sql = "DELETE FROM FlightSchedule WHERE FlightScheduleID = ?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, scheduleId);
            ps.executeUpdate();
        }
    }
}
