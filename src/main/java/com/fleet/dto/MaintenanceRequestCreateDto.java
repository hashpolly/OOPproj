package com.fleet.dto;

public record MaintenanceRequestCreateDto(
        String vehicleVin,
        String clientName,
        String issueDescription
) {
}
