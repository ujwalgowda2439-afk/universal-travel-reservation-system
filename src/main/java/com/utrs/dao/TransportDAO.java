package com.utrs.dao;

import com.utrs.config.DBConnection;
import com.utrs.model.TransportSystem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Module 2: Transportation System Management DAO
 */
public class TransportDAO {

    public int addTransportSystem(TransportSystem ts) throws SQLException {
        String sql = "INSERT INTO transport_system (transport_code, transport_name, transport_type, operator_name, total_capacity, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ts.getTransportCode());
            ps.setString(2, ts.getTransportName());
            ps.setString(3, ts.getTransportType());
            ps.setString(4, ts.getOperatorName());
            ps.setInt(5, ts.getTotalCapacity());
            ps.setString(6, ts.getStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    ts.setTransportId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean updateTransportStatus(int transportId, String status) throws SQLException {
        String sql = "UPDATE transport_system SET status = ? WHERE transport_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, transportId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<TransportSystem> getAllTransportSystems() throws SQLException {
        String sql = "SELECT * FROM transport_system ORDER BY transport_id";
        List<TransportSystem> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                TransportSystem ts = new TransportSystem();
                ts.setTransportId(rs.getInt("transport_id"));
                ts.setTransportCode(rs.getString("transport_code"));
                ts.setTransportName(rs.getString("transport_name"));
                ts.setTransportType(rs.getString("transport_type"));
                ts.setOperatorName(rs.getString("operator_name"));
                ts.setTotalCapacity(rs.getInt("total_capacity"));
                ts.setStatus(rs.getString("status"));
                list.add(ts);
            }
        }
        return list;
    }
}
