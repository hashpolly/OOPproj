package com.fleet.repository;

import com.fleet.model.MaintenanceRequest;
import com.fleet.model.RequestStatus;

import java.util.List;
import java.util.Optional;

public interface MaintenanceRequestRepository {
    List<MaintenanceRequest> findAll();
    List<MaintenanceRequest> findByStatus(RequestStatus status);
    List<MaintenanceRequest> findByVehicleVin(String vin);
    Optional<MaintenanceRequest> findById(Long id);
    Optional<MaintenanceRequest> findNextPending();
    MaintenanceRequest save(MaintenanceRequest request);
    MaintenanceRequest update(MaintenanceRequest request);
    boolean deleteById(Long id);
    long countByStatus(RequestStatus status);
}
