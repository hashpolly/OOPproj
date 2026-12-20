package com.fleet.dto;

import java.util.List;

public record VehicleRequestDto(
        String vin,
        String type,
        String brand,
        String model,
        Integer year,
        Double price,
        String engineType,
        Integer horsepower,
        Integer seatingCapacity,
        Boolean isElectric,
        Double payloadCapacity,
        String gpsModel,
        List<Long> equipmentIds
) {
}
