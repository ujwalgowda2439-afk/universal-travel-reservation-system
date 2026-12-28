package com.utrs.dao;

import com.utrs.config.DBConnection;
import com.utrs.model.Seat;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Module 4: Seat Availability and Selection DAO
 */
public class SeatDAO {

    public List<Seat> getAvailableSeatsForTrip(int tripId) throws SQLException {
        String sql = "SELECT s.*, ROUND(t.base_fare * s.fare_multiplier, 2) AS computed_fare " +
                     "FROM seat s " +
                     "INNER JOIN trip t ON s.transport_id = t.transport_id " +
                     "WHERE t.trip_id = ? AND s.is_active = TRUE " +
                     "  AND NOT EXISTS ( " +
                     "      SELECT 1 FROM booking b " +
                     "      WHERE b.trip_id = t.trip_id " +
                     "        AND b.seat_id = s.seat_id " +
                     "        AND b.booking_status IN ('CONFIRMED', 'PENDING') " +
                     "  ) " +
                     "ORDER BY s.travel_class, s.seat_number";
        List<Seat> seats = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tripId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Seat s = new Seat();
                    s.setSeatId(rs.getInt("seat_id"));
                    s.setTransportId(rs.getInt("transport_id"));
                    s.setSeatNumber(rs.getString("seat_number"));
                    s.setTravelClass(rs.getString("travel_class"));
                    s.setSeatType(rs.getString("seat_type"));
                    s.setFareMultiplier(rs.getBigDecimal("fare_multiplier"));
                    s.setActive(rs.getBoolean("is_active"));
                    s.setComputedFare(rs.getBigDecimal("computed_fare"));
                    seats.add(s);
                }
            }
        }
        return seats;
    }
}
