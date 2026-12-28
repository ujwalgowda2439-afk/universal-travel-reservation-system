package com.utrs.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Trip {
    private int tripId;
    private int transportId;
    private String tripCode;
    private String origin;
    private String destination;
    private Timestamp departureTime;
    private Timestamp arrivalTime;
    private BigDecimal baseFare;
    private String tripStatus;

    // Joined display fields
    private String transportName;
    private String transportType;
    private int availableSeats;

    public Trip() {}

    public Trip(int transportId, String tripCode, String origin, String destination,
                Timestamp departureTime, Timestamp arrivalTime, BigDecimal baseFare) {
        this.transportId = transportId;
        this.tripCode = tripCode;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.baseFare = baseFare;
        this.tripStatus = "SCHEDULED";
    }

    public int getTripId() { return tripId; }
    public void setTripId(int tripId) { this.tripId = tripId; }

    public int getTransportId() { return transportId; }
    public void setTransportId(int transportId) { this.transportId = transportId; }

    public String getTripCode() { return tripCode; }
    public void setTripCode(String tripCode) { this.tripCode = tripCode; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public Timestamp getDepartureTime() { return departureTime; }
    public void setDepartureTime(Timestamp departureTime) { this.departureTime = departureTime; }

    public Timestamp getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(Timestamp arrivalTime) { this.arrivalTime = arrivalTime; }

    public BigDecimal getBaseFare() { return baseFare; }
    public void setBaseFare(BigDecimal baseFare) { this.baseFare = baseFare; }

    public String getTripStatus() { return tripStatus; }
    public void setTripStatus(String tripStatus) { this.tripStatus = tripStatus; }

    public String getTransportName() { return transportName; }
    public void setTransportName(String transportName) { this.transportName = transportName; }

    public String getTransportType() { return transportType; }
    public void setTransportType(String transportType) { this.transportType = transportType; }

    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }

    @Override
    public String toString() {
        return String.format("[%d] %-14s | %-6s | %-10s -> %-10s | Dep: %s | Fare: %.2f | Avail: %d",
                tripId, tripCode, transportType != null ? transportType : "-",
                origin, destination, departureTime, baseFare, availableSeats);
    }
}
