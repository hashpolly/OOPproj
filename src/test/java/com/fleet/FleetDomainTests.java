package com.fleet;

import com.fleet.model.Car;
import com.fleet.model.DiagnosticTool;
import com.fleet.model.EngineType;
import com.fleet.model.GPSNavigator;
import com.fleet.model.Truck;
import com.fleet.model.Vehicle;
import com.fleet.model.VehicleEfficiencyComparator;
import com.fleet.model.VehiclePriceComparator;
import com.fleet.model.VehicleYearComparator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FleetDomainTests {

    @Test
    void carAndTruckPolymorphismWorks() {
        Car electricCar = new Car("vin-10", "Tesla", "Model Y", 2025, 48000, EngineType.ELECTRIC, 350, 5, true);
        Car gasCar = new Car("vin-11", "Toyota", "Corolla", 2022, 22000, EngineType.GASOLINE, 169, 5, false);
        Truck truck = new Truck("vin-12", "Volvo", "FH", 2023, 115000, EngineType.DIESEL, 600, 20.0);

        assertEquals("VIN-10", electricCar.getVin());
        assertEquals(0.0, electricCar.calculateFuelEfficiency());
        assertEquals(150.0, electricCar.calculateMaintenanceCost());
        assertEquals(7.5, gasCar.calculateFuelEfficiency());
        assertEquals(300.0, gasCar.calculateMaintenanceCost());
        assertEquals(38.5, truck.calculateFuelEfficiency());
        assertEquals(800.0, truck.calculateMaintenanceCost());
    }

    @Test
    void comparatorsSortVehiclesCorrectly() {
        Vehicle v1 = new Car("VIN-B", "A", "M1", 2020, 30000, EngineType.GASOLINE, 150, 5, false);
        Vehicle v2 = new Truck("VIN-A", "B", "M2", 2024, 90000, EngineType.DIESEL, 500, 10.0);
        Vehicle v3 = new Car("VIN-C", "C", "M3", 2025, 40000, EngineType.ELECTRIC, 300, 5, true);

        List<Vehicle> list = new ArrayList<>(List.of(v1, v2, v3));

        list.sort(new VehiclePriceComparator());
        assertEquals("VIN-B", list.get(0).getVin());
        assertEquals("VIN-A", list.get(2).getVin());

        list.sort(new VehicleYearComparator());
        assertEquals("VIN-C", list.get(0).getVin());
        assertEquals("VIN-B", list.get(2).getVin());

        list.sort(new VehicleEfficiencyComparator());
        assertEquals("VIN-C", list.get(0).getVin());
        assertEquals("VIN-A", list.get(2).getVin());
    }

    @Test
    void engineTypeAndDiagnosticsWork() {
        assertEquals(EngineType.ELECTRIC, EngineType.fromString("electric"));
        assertEquals(EngineType.DIESEL, EngineType.fromString("diesel"));
        assertEquals(EngineType.GASOLINE, EngineType.fromString("petrol"));
        assertEquals(EngineType.UNKNOWN, EngineType.fromString("hybrid"));

        Car car = new Car("VIN-99", "Hyundai", "Ioniq 6", 2025, 45000, EngineType.ELECTRIC, 320, 5, true);
        car.setGpsNavigator(new GPSNavigator("Built-in Nav"));
        DiagnosticTool tool = new DiagnosticTool("Bosch Scanner");

        String report = car.runDiagnostics(tool);
        assertTrue(report.contains("Bosch Scanner"));
        assertTrue(report.contains("VIN-99"));
    }
}
