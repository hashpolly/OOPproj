package com.fleet.dto;

import com.fleet.model.MaintenanceRequest;

import java.time.LocalDateTime;

public record MaintenanceRequestResponseDto(
        Long id,
        String requestCode,
        String vehicleVin,
        String clientName,
        String issueDescription,
        String status,
        String mechanicName,
        Double maintenanceCost,
        String maintenanceNotes,
        LocalDateTime createdAt,
        LocalDateTime completedAt
) {
    public static MaintenanceRequestResponseDto from(MaintenanceRequest r) {
        return new MaintenanceRequestResponseDto(
                r.getId(),
                r.getRequestCode(),
                r.getVehicleVin(),
                r.getClientName(),
                r.getIssueDescription(),
                r.getStatus().name(),
                r.getMechanicName(),
                r.getMaintenanceCost(),
                r.getMaintenanceNotes(),
                r.getCreatedAt(),
                r.getCompletedAt()
        );
    }
}
