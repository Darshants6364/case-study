package com.airlinems.dao;

import com.airlinems.model.Carrier;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarrierDAO extends BaseDAO {

    private Carrier map(ResultSet rs) throws SQLException {
        Carrier c = new Carrier();
        c.setCarrierId(rs.getInt("CarrierID"));
        c.setCarrierName(rs.getString("CarrierName"));
        c.setDisc30(rs.getInt("DiscPct30dAdv"));
        c.setDisc60(rs.getInt("DiscPct60dAdv"));
        c.setDisc90(rs.getInt("DiscPct90dAdv"));
        c.setBulkDiscount(rs.getInt("BulkDiscPct"));
        c.setRefund2(rs.getInt("RefundPct2d"));
        c.setRefund10(rs.getInt("RefundPct10d"));
        c.setRefund20(rs.getInt("RefundPct20dPlus"));
        c.setSilverDisc(rs.getInt("SilverDiscPct"));
        c.setGoldDisc(rs.getInt("GoldDiscPct"));
        c.setPlatinumDisc(rs.getInt("PlatinumDiscPct"));
        return c;
    }

    public List<Carrier> listAll() throws SQLException {
        String sql = "SELECT * FROM Carrier ORDER BY CarrierName";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Carrier> list = new ArrayList<>();
            while (rs.next()) list.add(map(rs));
            return list;
        }
    }

    public void insert(Carrier c) throws SQLException {
        String sql = "INSERT INTO Carrier " +
            "(CarrierName, DiscPct30dAdv, DiscPct60dAdv, DiscPct90dAdv, BulkDiscPct, " +
            " RefundPct2d, RefundPct10d, RefundPct20dPlus, SilverDiscPct, GoldDiscPct, PlatinumDiscPct) " +
            "VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            int i=1;
            ps.setString(i++, c.getCarrierName());
            ps.setInt(i++, c.getDisc30());
            ps.setInt(i++, c.getDisc60());
            ps.setInt(i++, c.getDisc90());
            ps.setInt(i++, c.getBulkDiscount());
            ps.setInt(i++, c.getRefund2());
            ps.setInt(i++, c.getRefund10());
            ps.setInt(i++, c.getRefund20());
            ps.setInt(i++, c.getSilverDisc());
            ps.setInt(i++, c.getGoldDisc());
            ps.setInt(i++, c.getPlatinumDisc());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) c.setCarrierId(keys.getInt(1));
            }
        }
    }

    public void bulkInsert(List<Carrier> carriers) throws SQLException {
        String sql = "INSERT INTO Carrier " +
            "(CarrierName, DiscPct30dAdv, DiscPct60dAdv, DiscPct90dAdv, BulkDiscPct, " +
            " RefundPct2d, RefundPct10d, RefundPct20dPlus, SilverDiscPct, GoldDiscPct, PlatinumDiscPct) " +
            "VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (Carrier c : carriers) {
                int i=1;
                ps.setString(i++, c.getCarrierName());
                ps.setInt(i++, c.getDisc30());
                ps.setInt(i++, c.getDisc60());
                ps.setInt(i++, c.getDisc90());
                ps.setInt(i++, c.getBulkDiscount());
                ps.setInt(i++, c.getRefund2());
                ps.setInt(i++, c.getRefund10());
                ps.setInt(i++, c.getRefund20());
                ps.setInt(i++, c.getSilverDisc());
                ps.setInt(i++, c.getGoldDisc());
                ps.setInt(i++, c.getPlatinumDisc());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
    public void update(Carrier c) throws SQLException {
        String sql = "UPDATE Carrier SET CarrierName=?, DiscPct30dAdv=?, DiscPct60dAdv=?, DiscPct90dAdv=?, " +
                     "BulkDiscPct=?, RefundPct2d=?, RefundPct10d=?, RefundPct20dPlus=?, " +
                     "SilverDiscPct=?, GoldDiscPct=?, PlatinumDiscPct=? WHERE CarrierID=?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            int i=1;
            ps.setString(i++, c.getCarrierName());
            ps.setInt(i++, c.getDisc30());
            ps.setInt(i++, c.getDisc60());
            ps.setInt(i++, c.getDisc90());
            ps.setInt(i++, c.getBulkDiscount());
            ps.setInt(i++, c.getRefund2());
            ps.setInt(i++, c.getRefund10());
            ps.setInt(i++, c.getRefund20());
            ps.setInt(i++, c.getSilverDisc());
            ps.setInt(i++, c.getGoldDisc());
            ps.setInt(i++, c.getPlatinumDisc());
            ps.setInt(i++, c.getCarrierId());
            ps.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM Carrier WHERE CarrierID=?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
}
    public boolean existsById(int id) throws SQLException {
        final String sql = "SELECT 1 FROM Carrier WHERE CarrierID=?";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public java.util.Set<Integer> listIds() throws SQLException {
        final String sql = "SELECT CarrierID FROM Carrier";
        java.util.Set<Integer> ids = new java.util.HashSet<>();
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ids.add(rs.getInt(1));
        }
        return ids;
    }
}
