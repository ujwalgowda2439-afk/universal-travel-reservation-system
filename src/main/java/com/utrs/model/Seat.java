package com.utrs.model;

import java.math.BigDecimal;

public class Seat {
    private int seatId;
    private int transportId;
    private String seatNumber;
    private String travelClass;
    private String seatType;
    private BigDecimal fareMultiplier;
    private boolean active;

    // Computed fare for a specific trip
    private BigDecimal computedFare;

    public int getSeatId() { return seatId; }
    public void setSeatId(int seatId) { this.seatId = seatId; }

    public int getTransportId() { return transportId; }
    public void setTransportId(int transportId) { this.transportId = transportId; }

    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }

    public String getTravelClass() { return travelClass; }
    public void setTravelClass(String travelClass) { this.travelClass = travelClass; }

    public String getSeatType() { return seatType; }
    public void setSeatType(String seatType) { this.seatType = seatType; }

    public BigDecimal getFareMultiplier() { return fareMultiplier; }
    public void setFareMultiplier(BigDecimal fareMultiplier) { this.fareMultiplier = fareMultiplier; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public BigDecimal getComputedFare() { return computedFare; }
    public void setComputedFare(BigDecimal computedFare) { this.computedFare = computedFare; }

    @Override
    public String toString() {
        return String.format("[SeatID:%d] %-6s | %-15s | %-11s | Fare: %s",
                seatId, seatNumber, travelClass, seatType,
                computedFare != null ? String.format("%.2f", computedFare) : ("x" + fareMultiplier));
    }
}
