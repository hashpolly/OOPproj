package com.fleet.repository.jdbc;

import com.fleet.model.MaintenanceRequest;
import com.fleet.model.RequestStatus;
import com.fleet.repository.MaintenanceRequestRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcMaintenanceRequestRepository implements MaintenanceRequestRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String BASE_SELECT = """
            SELECT id, request_code, vehicle_vin, client_name, issue_description,
                   status, mechanic_name, maintenance_cost, maintenance_notes,
                   created_at, completed_at
            FROM maintenance_requests
            """;

    private static final RowMapper<MaintenanceRequest> REQUEST_ROW_MAPPER = (rs, rowNum) -> {
        Double cost = rs.getObject("maintenance_cost") != null ? rs.getDouble("maintenance_cost") : null;
        Timestamp createdTs = rs.getTimestamp("created_at");
        Timestamp completedTs = rs.getTimestamp("completed_at");
        return new MaintenanceRequest(
                rs.getLong("id"),
                rs.getString("request_code"),
                rs.getString("vehicle_vin"),
                rs.getString("client_name"),
                rs.getString("issue_description"),
                RequestStatus.valueOf(rs.getString("status")),
                rs.getString("mechanic_name"),
                cost,
                rs.getString("maintenance_notes"),
                createdTs != null ? createdTs.toLocalDateTime() : null,
                completedTs != null ? completedTs.toLocalDateTime() : null
        );
    };

    public JdbcMaintenanceRequestRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<MaintenanceRequest> findAll() {
        String sql = BASE_SELECT + " ORDER BY CASE WHEN status = 'PENDING' THEN 0 ELSE 1 END, created_at ASC, id ASC";
        return jdbcTemplate.query(sql, REQUEST_ROW_MAPPER);
    }

    @Override
    public List<MaintenanceRequest> findByStatus(RequestStatus status) {
        String sql = BASE_SELECT + " WHERE status = ? ORDER BY created_at ASC, id ASC";
        return jdbcTemplate.query(sql, REQUEST_ROW_MAPPER, status.name());
    }

    @Override
    public List<MaintenanceRequest> findByVehicleVin(String vin) {
        String sql = BASE_SELECT + " WHERE vehicle_vin = ? ORDER BY created_at DESC, id DESC";
        return jdbcTemplate.query(sql, REQUEST_ROW_MAPPER, vin);
    }

    @Override
    public Optional<MaintenanceRequest> findById(Long id) {
        String sql = BASE_SELECT + " WHERE id = ?";
        List<MaintenanceRequest> result = jdbcTemplate.query(sql, REQUEST_ROW_MAPPER, id);
        return result.stream().findFirst();
    }

    @Override
    public Optional<MaintenanceRequest> findNextPending() {
        String sql = BASE_SELECT + " WHERE status = 'PENDING' ORDER BY created_at ASC, id ASC LIMIT 1 FOR UPDATE SKIP LOCKED";
        List<MaintenanceRequest> result = jdbcTemplate.query(sql, REQUEST_ROW_MAPPER);
        return result.stream().findFirst();
    }

    @Override
    public MaintenanceRequest save(MaintenanceRequest request) {
        String sql = """
                INSERT INTO maintenance_requests (
                    request_code, vehicle_vin, client_name, issue_description,
                    status, mechanic_name, maintenance_cost, maintenance_notes
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id, created_at
                """;
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
            Timestamp createdTs = rs.getTimestamp("created_at");
            return new MaintenanceRequest(
                    rs.getLong("id"),
                    request.getRequestCode(),
                    request.getVehicleVin(),
                    request.getClientName(),
                    request.getIssueDescription(),
                    request.getStatus(),
                    request.getMechanicName(),
                    request.getMaintenanceCost(),
                    request.getMaintenanceNotes(),
                    createdTs != null ? createdTs.toLocalDateTime() : null,
                    request.getCompletedAt()
            );
        },
                request.getRequestCode(),
                request.getVehicleVin(),
                request.getClientName(),
                request.getIssueDescription(),
                request.getStatus().name(),
                request.getMechanicName(),
                request.getMaintenanceCost(),
                request.getMaintenanceNotes()
        );
    }

    @Override
    public MaintenanceRequest update(MaintenanceRequest request) {
        String sql = """
                UPDATE maintenance_requests
                SET status = ?, mechanic_name = ?, maintenance_cost = ?,
                    maintenance_notes = ?, completed_at = ?
                WHERE id = ?
                """;
        Timestamp completedTs = request.getCompletedAt() != null
                ? Timestamp.valueOf(request.getCompletedAt())
                : null;
        jdbcTemplate.update(sql,
                request.getStatus().name(),
                request.getMechanicName(),
                request.getMaintenanceCost(),
                request.getMaintenanceNotes(),
                completedTs,
                request.getId()
        );
        return request;
    }

    @Override
    public boolean deleteById(Long id) {
        int rows = jdbcTemplate.update("DELETE FROM maintenance_requests WHERE id = ?", id);
        return rows > 0;
    }

    @Override
    public long countByStatus(RequestStatus status) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM maintenance_requests WHERE status = ?",
                Long.class,
                status.name()
        );
        return count != null ? count : 0L;
    }
}
