package com.utrs.dao;

import com.utrs.config.DBConnection;
import com.utrs.model.Passenger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Module 1: Passenger Registration and Management DAO
 */
public class PassengerDAO {

    public int addPassenger(Passenger p) throws SQLException {
        String sql = "INSERT INTO passenger (full_name, email, phone, gender, date_of_birth, id_proof_type, id_proof_number, address) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getFullName());
            ps.setString(2, p.getEmail());
            ps.setString(3, p.getPhone());
            ps.setString(4, p.getGender());
            ps.setDate(5, p.getDateOfBirth());
            ps.setString(6, p.getIdProofType());
            ps.setString(7, p.getIdProofNumber());
            ps.setString(8, p.getAddress());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    p.setPassengerId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean updatePassengerContact(int passengerId, String newEmail, String newPhone, String newAddress) throws SQLException {
        String sql = "UPDATE passenger SET email = ?, phone = ?, address = ? WHERE passenger_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newEmail);
            ps.setString(2, newPhone);
            ps.setString(3, newAddress);
            ps.setInt(4, passengerId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deletePassenger(int passengerId) throws SQLException {
        String sql = "DELETE FROM passenger WHERE passenger_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, passengerId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Passenger> searchPassengers(String keyword) throws SQLException {
        String sql = "SELECT * FROM passenger WHERE full_name LIKE ? OR email LIKE ? OR phone LIKE ? ORDER BY passenger_id";
        List<Passenger> list = new ArrayList<>();
        String pattern = "%" + keyword + "%";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Passenger> getAllPassengers() throws SQLException {
        String sql = "SELECT * FROM passenger ORDER BY passenger_id";
        List<Passenger> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Passenger mapRow(ResultSet rs) throws SQLException {
        Passenger p = new Passenger();
        p.setPassengerId(rs.getInt("passenger_id"));
        p.setFullName(rs.getString("full_name"));
        p.setEmail(rs.getString("email"));
        p.setPhone(rs.getString("phone"));
        p.setGender(rs.getString("gender"));
        p.setDateOfBirth(rs.getDate("date_of_birth"));
        p.setIdProofType(rs.getString("id_proof_type"));
        p.setIdProofNumber(rs.getString("id_proof_number"));
        p.setAddress(rs.getString("address"));
        return p;
    }
}
