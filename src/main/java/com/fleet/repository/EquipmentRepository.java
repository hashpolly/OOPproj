package com.fleet.repository;

import com.fleet.model.Equipment;

import java.util.List;
import java.util.Optional;

public interface EquipmentRepository {
    List<Equipment> findAll();
    Optional<Equipment> findById(Long id);
    Optional<Equipment> findByName(String name);
    List<Equipment> findByVehicleVin(String vin);
    Equipment save(Equipment equipment);
    boolean deleteById(Long id);
    void replaceVehicleEquipment(String vin, List<Long> equipmentIds);
}
