package com.fleet.repository;

import com.fleet.model.Vehicle;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository {
    List<Vehicle> findAll();
    Optional<Vehicle> findByVin(String vin);
    List<Vehicle> findByMaxPrice(double maxPrice);
    boolean existsByVin(String vin);
    Vehicle save(Vehicle vehicle);
    Vehicle update(Vehicle vehicle);
    boolean deleteByVin(String vin);
}
