package com.fleet.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class MaintenanceRequest {
    private Long id;
    private String requestCode;
    private String vehicleVin;
    private String clientName;
    private String issueDescription;
    private RequestStatus status;
    private String mechanicName;
    private Double maintenanceCost;
    private String maintenanceNotes;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public MaintenanceRequest(String requestCode, String vehicleVin, String clientName, String issueDescription) {
        this(null, requestCode, vehicleVin, clientName, issueDescription,
                RequestStatus.PENDING, null, null, null, LocalDateTime.now(), null);
    }

    public MaintenanceRequest(Long id, String requestCode, String vehicleVin, String clientName,
                              String issueDescription, RequestStatus status, String mechanicName,
                              Double maintenanceCost, String maintenanceNotes,
                              LocalDateTime createdAt, LocalDateTime completedAt) {
        this.id = id;
        this.requestCode = requestCode;
        this.vehicleVin = vehicleVin != null ? vehicleVin.trim().toUpperCase() : "";
        this.clientName = clientName != null ? clientName.trim() : "";
        this.issueDescription = issueDescription != null ? issueDescription.trim() : "";
        this.status = status != null ? status : RequestStatus.PENDING;
        this.mechanicName = mechanicName;
        this.maintenanceCost = maintenanceCost;
        this.maintenanceNotes = maintenanceNotes;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
    }

    public Long getId() { return id; }
    public String getRequestCode() { return requestCode; }
    public String getVehicleVin() { return vehicleVin; }
    public String getClientName() { return clientName; }
    public String getIssueDescription() { return issueDescription; }
    public RequestStatus getStatus() { return status; }
    public String getMechanicName() { return mechanicName; }
    public Double getMaintenanceCost() { return maintenanceCost; }
    public String getMaintenanceNotes() { return maintenanceNotes; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }

    public void setStatus(RequestStatus status) { this.status = status; }
    public void setMechanicName(String mechanicName) { this.mechanicName = mechanicName; }
    public void setMaintenanceCost(Double maintenanceCost) { this.maintenanceCost = maintenanceCost; }
    public void setMaintenanceNotes(String maintenanceNotes) { this.maintenanceNotes = maintenanceNotes; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MaintenanceRequest that)) return false;
        return Objects.equals(requestCode, that.requestCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(requestCode);
    }

    @Override
    public String toString() {
        return "Req #" + requestCode + " (" + clientName + "): " + issueDescription
                + " [VIN: " + vehicleVin + ", status=" + status + "]";
    }
}
