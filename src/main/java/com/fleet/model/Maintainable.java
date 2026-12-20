package com.fleet.model;

public interface Maintainable {
    void performMaintenance();
    double calculateMaintenanceCost();

    default String getMaintenanceReport() {
        return "Standard maintenance completed.";
    }
}
