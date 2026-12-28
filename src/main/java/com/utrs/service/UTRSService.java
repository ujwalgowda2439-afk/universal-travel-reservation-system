package com.utrs.service;

import com.utrs.dao.*;
import com.utrs.model.*;

import java.sql.SQLException;
import java.util.List;

/**
 * Service Layer coordinating all 7 Core UTRS Modules.
 */
public class UTRSService {
    private final PassengerDAO passengerDAO = new PassengerDAO();
    private final TransportDAO transportDAO = new TransportDAO();
    private final TripDAO tripDAO = new TripDAO();
    private final SeatDAO seatDAO = new SeatDAO();
    private final BookingDAO bookingDAO = new BookingDAO();

    // Module 1: Passenger Management
    public int registerPassenger(Passenger p) throws SQLException {
        return passengerDAO.addPassenger(p);
    }

    public boolean updatePassengerContact(int id, String email, String phone, String address) throws SQLException {
        return passengerDAO.updatePassengerContact(id, email, phone, address);
    }

    public boolean deletePassenger(int id) throws SQLException {
        return passengerDAO.deletePassenger(id);
    }

    public List<Passenger> searchPassengers(String keyword) throws SQLException {
        return passengerDAO.searchPassengers(keyword);
    }

    public List<Passenger> listPassengers() throws SQLException {
        return passengerDAO.getAllPassengers();
    }

    // Module 2: Transport System Management
    public int addTransportSystem(TransportSystem ts) throws SQLException {
        return transportDAO.addTransportSystem(ts);
    }

    public boolean updateTransportStatus(int id, String status) throws SQLException {
        return transportDAO.updateTransportStatus(id, status);
    }

    public List<TransportSystem> listTransportSystems() throws SQLException {
        return transportDAO.getAllTransportSystems();
    }

    // Module 3: Trip Management
    public int scheduleTrip(Trip trip) throws SQLException {
        return tripDAO.addTrip(trip);
    }

    public List<Trip> listAvailableTrips() throws SQLException {
        return tripDAO.getAvailableTrips();
    }

    // Module 4: Seat Availability
    public List<Seat> getAvailableSeats(int tripId) throws SQLException {
        return seatDAO.getAvailableSeatsForTrip(tripId);
    }

    // Module 5, 6, 7: Booking, Search & Food Preference
    public Booking bookTicket(int passengerId, int tripId, int seatId, String foodPreference) throws SQLException {
        return bookingDAO.createBooking(passengerId, tripId, seatId, foodPreference);
    }

    public void cancelTicket(String bookingReference) throws SQLException {
        bookingDAO.cancelBooking(bookingReference);
    }

    public boolean updateFoodPreference(String bookingReference, String foodPreference) throws SQLException {
        return bookingDAO.updateFoodPreference(bookingReference, foodPreference);
    }

    public List<Booking> searchBookingsByPassenger(String keyword) throws SQLException {
        return bookingDAO.searchBookingsByPassenger(keyword);
    }

    public List<Booking> listAllBookings() throws SQLException {
        return bookingDAO.getAllBookings();
    }

    public String runTransactionDemo() throws SQLException {
        return bookingDAO.demonstrateTransactionWithSavepoint();
    }
}
