package com.fleet.dto;

import com.fleet.model.Maintainable;
import com.fleet.model.Vehicle;

import java.util.List;

public record VehicleResponseDto(
        String vin,
        String type,
        String brand,
        String model,
        int year,
        double price,
        String engineType,
        int horsepower,
        int seatingCapacity,
        boolean isElectric,
        double payloadCapacity,
        double fuelEfficiency,
        double maintenanceCost,
        String gpsModel,
        List<EquipmentDto> equipment
) {
    public static VehicleResponseDto from(Vehicle v) {
        double maintCost = (v instanceof Maintainable m) ? m.calculateMaintenanceCost() : 0.0;
        List<EquipmentDto> equipmentDtos = v.getEquipmentList().stream()
                .map(EquipmentDto::from)
                .toList();
        return new VehicleResponseDto(
                v.getVin(),
                v.getType(),
                v.getBrand(),
                v.getModel(),
                v.getYear(),
                v.getPrice(),
                v.getEngine().getType().name(),
                v.getEngine().getHorsepower(),
                v.getSeatingCapacity(),
                v.isElectric(),
                v.getPayloadCapacity(),
                v.calculateFuelEfficiency(),
                maintCost,
                v.getGpsNavigator() != null ? v.getGpsNavigator().getModel() : null,
                equipmentDtos
        );
    }
}
