package com.fleet.repository.jdbc;

import com.fleet.model.Equipment;
import com.fleet.repository.EquipmentRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class JdbcEquipmentRepository implements EquipmentRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final RowMapper<Equipment> EQUIPMENT_ROW_MAPPER = (rs, rowNum) -> new Equipment(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getString("description")
    );

    public JdbcEquipmentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Equipment> findAll() {
        String sql = "SELECT id, name, description FROM equipment ORDER BY name ASC";
        return jdbcTemplate.query(sql, EQUIPMENT_ROW_MAPPER);
    }

    @Override
    public Optional<Equipment> findById(Long id) {
        String sql = "SELECT id, name, description FROM equipment WHERE id = ?";
        List<Equipment> result = jdbcTemplate.query(sql, EQUIPMENT_ROW_MAPPER, id);
        return result.stream().findFirst();
    }

    @Override
    public Optional<Equipment> findByName(String name) {
        String sql = "SELECT id, name, description FROM equipment WHERE LOWER(name) = LOWER(?)";
        List<Equipment> result = jdbcTemplate.query(sql, EQUIPMENT_ROW_MAPPER, name);
        return result.stream().findFirst();
    }

    @Override
    public List<Equipment> findByVehicleVin(String vin) {
        String sql = """
                SELECT e.id, e.name, e.description
                FROM equipment e
                JOIN vehicle_equipment ve ON ve.equipment_id = e.id
                WHERE ve.vehicle_vin = ?
                ORDER BY e.name ASC
                """;
        return jdbcTemplate.query(sql, EQUIPMENT_ROW_MAPPER, vin);
    }

    @Override
    public Equipment save(Equipment equipment) {
        String sql = "INSERT INTO equipment (name, description) VALUES (?, ?) RETURNING id";
        Long generatedId = jdbcTemplate.queryForObject(sql, Long.class, equipment.getName(), equipment.getDescription());
        equipment.setId(generatedId);
        return equipment;
    }

    @Override
    public boolean deleteById(Long id) {
        int rows = jdbcTemplate.update("DELETE FROM equipment WHERE id = ?", id);
        return rows > 0;
    }

    @Override
    public void replaceVehicleEquipment(String vin, List<Long> equipmentIds) {
        jdbcTemplate.update("DELETE FROM vehicle_equipment WHERE vehicle_vin = ?", vin);
        if (equipmentIds == null || equipmentIds.isEmpty()) {
            return;
        }
        String insertSql = """
                INSERT INTO vehicle_equipment (vehicle_vin, equipment_id)
                VALUES (?, ?)
                ON CONFLICT DO NOTHING
                """;
        for (Long equipmentId : equipmentIds) {
            jdbcTemplate.update(insertSql, vin, equipmentId);
        }
    }
}
