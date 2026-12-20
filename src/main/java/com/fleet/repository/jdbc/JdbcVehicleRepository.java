package com.fleet.repository.jdbc;

import com.fleet.model.Car;
import com.fleet.model.EngineType;
import com.fleet.model.Equipment;
import com.fleet.model.GPSNavigator;
import com.fleet.model.Truck;
import com.fleet.model.Vehicle;
import com.fleet.repository.EquipmentRepository;
import com.fleet.repository.VehicleRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class JdbcVehicleRepository implements VehicleRepository {

    private final JdbcTemplate jdbcTemplate;
    private final EquipmentRepository equipmentRepository;

    private static final String BASE_SELECT = """
            SELECT vin, vehicle_type, brand, model, manufacture_year, price,
                   engine_type, horsepower, seating_capacity, is_electric, payload_capacity, gps_model
            FROM vehicles
            """;

    private static final RowMapper<Vehicle> VEHICLE_ROW_MAPPER = (rs, rowNum) -> {
        String vin = rs.getString("vin");
        String type = rs.getString("vehicle_type");
        String brand = rs.getString("brand");
        String model = rs.getString("model");
        int year = rs.getInt("manufacture_year");
        double price = rs.getDouble("price");
        EngineType engineType = EngineType.fromString(rs.getString("engine_type"));
        int horsepower = rs.getInt("horsepower");
        int seats = rs.getInt("seating_capacity");
        boolean isElectric = rs.getBoolean("is_electric");
        double payload = rs.getDouble("payload_capacity");
        String gpsModel = rs.getString("gps_model");

        Vehicle vehicle;
        if ("Truck".equalsIgnoreCase(type)) {
            vehicle = new Truck(vin, brand, model, year, price, engineType, horsepower, payload);
        } else {
            vehicle = new Car(vin, brand, model, year, price, engineType, horsepower, seats, isElectric);
        }

        if (gpsModel != null && !gpsModel.isBlank()) {
            vehicle.setGpsNavigator(new GPSNavigator(gpsModel));
        }
        return vehicle;
    };

    public JdbcVehicleRepository(JdbcTemplate jdbcTemplate, EquipmentRepository equipmentRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.equipmentRepository = equipmentRepository;
    }

    @Override
    public List<Vehicle> findAll() {
        List<Vehicle> vehicles = jdbcTemplate.query(BASE_SELECT + " ORDER BY vin ASC", VEHICLE_ROW_MAPPER);
        attachEquipment(vehicles);
        return vehicles;
    }

    @Override
    public Optional<Vehicle> findByVin(String vin) {
        String sql = BASE_SELECT + " WHERE vin = ?";
        List<Vehicle> result = jdbcTemplate.query(sql, VEHICLE_ROW_MAPPER, vin);
        if (result.isEmpty()) {
            return Optional.empty();
        }
        Vehicle vehicle = result.get(0);
        vehicle.setEquipmentList(equipmentRepository.findByVehicleVin(vehicle.getVin()));
        return Optional.of(vehicle);
    }

    @Override
    public List<Vehicle> findByMaxPrice(double maxPrice) {
        String sql = BASE_SELECT + " WHERE price <= ? ORDER BY price ASC";
        List<Vehicle> vehicles = jdbcTemplate.query(sql, VEHICLE_ROW_MAPPER, maxPrice);
        attachEquipment(vehicles);
        return vehicles;
    }

    @Override
    public boolean existsByVin(String vin) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM vehicles WHERE vin = ?",
                Integer.class,
                vin
        );
        return count != null && count > 0;
    }

    @Override
    public Vehicle save(Vehicle vehicle) {
        String sql = """
                INSERT INTO vehicles (
                    vin, vehicle_type, brand, model, manufacture_year, price,
                    engine_type, horsepower, seating_capacity, is_electric, payload_capacity, gps_model
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        String gpsModel = vehicle.getGpsNavigator() != null ? vehicle.getGpsNavigator().getModel() : null;
        jdbcTemplate.update(sql,
                vehicle.getVin(),
                vehicle.getType(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getYear(),
                vehicle.getPrice(),
                vehicle.getEngine().getType().name(),
                vehicle.getEngine().getHorsepower(),
                vehicle.getSeatingCapacity(),
                vehicle.isElectric(),
                vehicle.getPayloadCapacity(),
                gpsModel
        );
        return vehicle;
    }

    @Override
    public Vehicle update(Vehicle vehicle) {
        String sql = """
                UPDATE vehicles
                SET vehicle_type = ?, brand = ?, model = ?, manufacture_year = ?, price = ?,
                    engine_type = ?, horsepower = ?, seating_capacity = ?, is_electric = ?,
                    payload_capacity = ?, gps_model = ?
                WHERE vin = ?
                """;
        String gpsModel = vehicle.getGpsNavigator() != null ? vehicle.getGpsNavigator().getModel() : null;
        jdbcTemplate.update(sql,
                vehicle.getType(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getYear(),
                vehicle.getPrice(),
                vehicle.getEngine().getType().name(),
                vehicle.getEngine().getHorsepower(),
                vehicle.getSeatingCapacity(),
                vehicle.isElectric(),
                vehicle.getPayloadCapacity(),
                gpsModel,
                vehicle.getVin()
        );
        return vehicle;
    }

    @Override
    public boolean deleteByVin(String vin) {
        int rows = jdbcTemplate.update("DELETE FROM vehicles WHERE vin = ?", vin);
        return rows > 0;
    }

    private void attachEquipment(List<Vehicle> vehicles) {
        if (vehicles.isEmpty()) {
            return;
        }
        String sql = """
                SELECT ve.vehicle_vin, e.id, e.name, e.description
                FROM vehicle_equipment ve
                JOIN equipment e ON e.id = ve.equipment_id
                ORDER BY e.name ASC
                """;
        Map<String, List<Equipment>> equipmentByVin = new HashMap<>();
        jdbcTemplate.query(sql, rs -> {
            String vin = rs.getString("vehicle_vin");
            Equipment eq = new Equipment(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("description")
            );
            equipmentByVin.computeIfAbsent(vin, k -> new ArrayList<>()).add(eq);
        });
        for (Vehicle vehicle : vehicles) {
            vehicle.setEquipmentList(equipmentByVin.getOrDefault(vehicle.getVin(), List.of()));
        }
    }
}
