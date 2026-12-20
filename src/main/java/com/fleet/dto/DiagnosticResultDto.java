package com.fleet.dto;

public record DiagnosticResultDto(
        String vin,
        String vehicleName,
        String scannerName,
        String report
) {
}
