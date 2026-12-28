package com.utrs.dao;

import com.utrs.config.DBConnection;
import com.utrs.model.Trip;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Module 3: Trip Management and Scheduling DAO
 */
public class TripDAO {

    public int addTrip(Trip trip) throws SQLException {
        String sql = "INSERT INTO trip (transport_id, trip_code, origin, destination, departure_time, arrival_time, base_fare, trip_status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, trip.getTransportId());
            ps.setString(2, trip.getTripCode());
            ps.setString(3, trip.getOrigin());
            ps.setString(4, trip.getDestination());
            ps.setTimestamp(5, trip.getDepartureTime());
            ps.setTimestamp(6, trip.getArrivalTime());
            ps.setBigDecimal(7, trip.getBaseFare());
            ps.setString(8, trip.getTripStatus());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    trip.setTripId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public List<Trip> getAvailableTrips() throws SQLException {
        String sql = "SELECT * FROM vw_available_trips ORDER BY departure_time";
        List<Trip> trips = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Trip t = new Trip();
                t.setTripId(rs.getInt("trip_id"));
                t.setTransportId(rs.getInt("transport_id"));
                t.setTripCode(rs.getString("trip_code"));
                t.setTransportName(rs.getString("transport_name"));
                t.setTransportType(rs.getString("transport_type"));
                t.setOrigin(rs.getString("origin"));
                t.setDestination(rs.getString("destination"));
                t.setDepartureTime(rs.getTimestamp("departure_time"));
                t.setArrivalTime(rs.getTimestamp("arrival_time"));
                t.setBaseFare(rs.getBigDecimal("base_fare"));
                t.setTripStatus(rs.getString("trip_status"));
                t.setAvailableSeats(rs.getInt("available_seats"));
                trips.add(t);
            }
        }
        return trips;
    }
}
