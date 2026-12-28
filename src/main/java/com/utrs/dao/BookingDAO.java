package com.utrs.dao;

import com.utrs.config.DBConnection;
import com.utrs.model.Booking;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Modules 5, 6 & 7: Travel Booking, Search, Food/Class Preferences,
 * and JDBC Transaction/Savepoint Demonstrations
 */
public class BookingDAO {

    /**
     * Calls stored procedure sp_create_booking which uses FOR UPDATE locking
     * and transactional integrity.
     */
    public Booking createBooking(int passengerId, int tripId, int seatId, String foodPreference) throws SQLException {
        String call = "{CALL sp_create_booking(?, ?, ?, ?, ?, ?, ?)}";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall(call)) {
            cs.setInt(1, passengerId);
            cs.setInt(2, tripId);
            cs.setInt(3, seatId);
            cs.setString(4, foodPreference);
            cs.registerOutParameter(5, Types.INTEGER);
            cs.registerOutParameter(6, Types.VARCHAR);
            cs.registerOutParameter(7, Types.DECIMAL);
            cs.execute();

            int bookingId = cs.getInt(5);
            String ref = cs.getString(6);
            BigDecimal totalFare = cs.getBigDecimal(7);

            Booking b = new Booking();
            b.setBookingId(bookingId);
            b.setBookingReference(ref);
            b.setPassengerId(passengerId);
            b.setTripId(tripId);
            b.setSeatId(seatId);
            b.setFoodPreference(foodPreference);
            b.setTotalFare(totalFare);
            b.setBookingStatus("CONFIRMED");
            return b;
        }
    }

    public void cancelBooking(String bookingReference) throws SQLException {
        String call = "{CALL sp_cancel_booking(?)}";
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall(call)) {
            cs.setString(1, bookingReference);
            cs.execute();
        }
    }

    public boolean updateFoodPreference(String bookingReference, String foodPreference) throws SQLException {
        String sql = "UPDATE booking SET food_preference = ? WHERE booking_reference = ? AND booking_status = 'CONFIRMED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, foodPreference);
            ps.setString(2, bookingReference);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Booking> searchBookingsByPassenger(String keyword) throws SQLException {
        String call = "{CALL sp_search_bookings_by_passenger(?)}";
        List<Booking> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             CallableStatement cs = conn.prepareCall(call)) {
            cs.setString(1, keyword);
            try (ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    results.add(mapDetailRow(rs));
                }
            }
        }
        return results;
    }

    public List<Booking> getAllBookings() throws SQLException {
        String sql = "SELECT * FROM vw_booking_details ORDER BY booked_at DESC";
        List<Booking> results = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                results.add(mapDetailRow(rs));
            }
        }
        return results;
    }

    /**
     * Academic Demonstration: JDBC Transaction with COMMIT, SAVEPOINT, and ROLLBACK.
     */
    public String demonstrateTransactionWithSavepoint() throws SQLException {
        StringBuilder log = new StringBuilder();
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            log.append("1. AutoCommit disabled (Transaction started).\n");

            String insertSql = "INSERT INTO passenger (full_name, email, phone, gender, date_of_birth, id_proof_type, id_proof_number, address) " +
                               "VALUES ('Savepoint Demo', 'sp.demo@example.com', '9998887770', 'OTHER', '2000-02-02', 'NATIONAL_ID', 'NID-SP-999', 'Demo City')";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.executeUpdate();
            }
            Savepoint sp1 = conn.setSavepoint("AFTER_PASSENGER_INSERT");
            log.append("2. Inserted temporary passenger and created SAVEPOINT 'AFTER_PASSENGER_INSERT'.\n");

            // Update a fare temporarily, then roll back to savepoint
            try (PreparedStatement ps2 = conn.prepareStatement("UPDATE trip SET base_fare = base_fare + 100 WHERE trip_id = 1")) {
                ps2.executeUpdate();
            }
            log.append("3. Temporarily modified trip_id=1 base_fare.\n");

            conn.rollback(sp1);
            log.append("4. Rolled back to SAVEPOINT (trip fare change undone; passenger insert preserved).\n");

            // Rollback entire demo transaction so sample data remains clean
            conn.rollback();
            log.append("5. Rolled back full demo transaction so database stays clean.\n");
            conn.setAutoCommit(true);
        }
        return log.toString();
    }

    private Booking mapDetailRow(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getInt("booking_id"));
        b.setBookingReference(rs.getString("booking_reference"));
        b.setBookingStatus(rs.getString("booking_status"));
        b.setBookedAt(rs.getTimestamp("booked_at"));
        b.setPassengerId(rs.getInt("passenger_id"));
        b.setPassengerName(rs.getString("passenger_name"));
        b.setPassengerEmail(rs.getString("email"));
        b.setTripId(rs.getInt("trip_id"));
        b.setTripCode(rs.getString("trip_code"));
        b.setOrigin(rs.getString("origin"));
        b.setDestination(rs.getString("destination"));
        b.setTransportId(rs.getInt("transport_id"));
        b.setTransportType(rs.getString("transport_type"));
        b.setSeatId(rs.getInt("seat_id"));
        b.setSeatNumber(rs.getString("seat_number"));
        b.setTravelClass(rs.getString("travel_class"));
        b.setFoodPreference(rs.getString("food_preference"));
        b.setTotalFare(rs.getBigDecimal("total_fare"));
        return b;
    }
}
