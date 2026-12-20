package com.fleet.dto;

import com.fleet.model.Equipment;

public record EquipmentDto(
        Long id,
        String name,
        String description
) {
    public static EquipmentDto from(Equipment equipment) {
        return new EquipmentDto(equipment.getId(), equipment.getName(), equipment.getDescription());
    }
}
