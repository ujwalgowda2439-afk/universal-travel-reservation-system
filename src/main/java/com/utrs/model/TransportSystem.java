package com.utrs.model;

public class TransportSystem {
    private int transportId;
    private String transportCode;
    private String transportName;
    private String transportType;
    private String operatorName;
    private int totalCapacity;
    private String status;

    public TransportSystem() {}

    public TransportSystem(String transportCode, String transportName, String transportType,
                           String operatorName, int totalCapacity, String status) {
        this.transportCode = transportCode;
        this.transportName = transportName;
        this.transportType = transportType;
        this.operatorName = operatorName;
        this.totalCapacity = totalCapacity;
        this.status = status;
    }

    public int getTransportId() { return transportId; }
    public void setTransportId(int transportId) { this.transportId = transportId; }

    public String getTransportCode() { return transportCode; }
    public void setTransportCode(String transportCode) { this.transportCode = transportCode; }

    public String getTransportName() { return transportName; }
    public void setTransportName(String transportName) { this.transportName = transportName; }

    public String getTransportType() { return transportType; }
    public void setTransportType(String transportType) { this.transportType = transportType; }

    public String getOperatorName() { return operatorName; }
    public void setOperatorName(String operatorName) { this.operatorName = operatorName; }

    public int getTotalCapacity() { return totalCapacity; }
    public void setTotalCapacity(int totalCapacity) { this.totalCapacity = totalCapacity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return String.format("[%d] %-8s | %-24s | %-6s | %-20s | Cap: %3d | %s",
                transportId, transportCode, transportName, transportType, operatorName, totalCapacity, status);
    }
}
