package com.fleet.service;

import com.fleet.dto.MaintenanceRequestCreateDto;
import com.fleet.dto.MaintenanceRequestResponseDto;
import com.fleet.exception.ResourceNotFoundException;
import com.fleet.exception.ValidationException;
import com.fleet.model.Maintainable;
import com.fleet.model.MaintenanceRequest;
import com.fleet.model.RequestStatus;
import com.fleet.model.Vehicle;
import com.fleet.repository.MaintenanceRequestRepository;
import com.fleet.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class MaintenanceService {

    private final MaintenanceRequestRepository requestRepository;
    private final VehicleRepository vehicleRepository;

    public MaintenanceService(MaintenanceRequestRepository requestRepository,
                              VehicleRepository vehicleRepository) {
        this.requestRepository = requestRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public List<MaintenanceRequestResponseDto> getRequests(String status, String vin) {
        boolean hasVin = vin != null && !vin.isBlank();
        boolean hasStatus = status != null && !status.isBlank() && !status.equalsIgnoreCase("ALL");
        RequestStatus parsedStatus = hasStatus ? parseStatus(status) : null;

        List<MaintenanceRequest> list;
        if (hasVin) {
            list = requestRepository.findByVehicleVin(vin.trim().toUpperCase(Locale.ROOT));
            if (parsedStatus != null) {
                list = list.stream()
                        .filter(r -> r.getStatus() == parsedStatus)
                        .toList();
            }
        } else if (parsedStatus != null) {
            list = requestRepository.findByStatus(parsedStatus);
        } else {
            list = requestRepository.findAll();
        }
        return list.stream()
                .map(MaintenanceRequestResponseDto::from)
                .toList();
    }

    @Transactional
    public MaintenanceRequestResponseDto submitRequest(MaintenanceRequestCreateDto dto) {
        if (dto == null) {
            throw new ValidationException("Тело запроса пусто");
        }
        if (dto.vehicleVin() == null || dto.vehicleVin().isBlank()) {
            throw new ValidationException("Укажите VIN автомобиля");
        }
        if (dto.clientName() == null || dto.clientName().isBlank()) {
            throw new ValidationException("Укажите имя клиента");
        }
        if (dto.issueDescription() == null || dto.issueDescription().isBlank()) {
            throw new ValidationException("Опишите проблему");
        }

        String vin = dto.vehicleVin().trim().toUpperCase(Locale.ROOT);
        if (!vehicleRepository.existsByVin(vin)) {
            throw new ResourceNotFoundException("Заявка отклонена: машина с VIN '" + vin + "' не найдена");
        }

        String requestCode = "REQ-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT);
        MaintenanceRequest request = new MaintenanceRequest(
                requestCode,
                vin,
                dto.clientName(),
                dto.issueDescription()
        );
        MaintenanceRequest saved = requestRepository.save(request);
        return MaintenanceRequestResponseDto.from(saved);
    }

    @Transactional
    public MaintenanceRequestResponseDto processNextRequest(String mechanicName) {
        MaintenanceRequest next = requestRepository.findNextPending()
                .orElseThrow(() -> new ResourceNotFoundException("Очередь заявок пуста"));
        return executeMaintenance(next, mechanicName);
    }

    @Transactional
    public MaintenanceRequestResponseDto completeRequest(Long id, String mechanicName) {
        MaintenanceRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заявка с ID=" + id + " не найдена"));
        if (request.getStatus() == RequestStatus.COMPLETED) {
            throw new ValidationException("Заявка #" + request.getRequestCode() + " уже выполнена");
        }
        return executeMaintenance(request, mechanicName);
    }

    @Transactional
    public void deleteRequest(Long id) {
        boolean deleted = requestRepository.deleteById(id);
        if (!deleted) {
            throw new ResourceNotFoundException("Заявка с ID=" + id + " не найдена");
        }
    }

    private MaintenanceRequestResponseDto executeMaintenance(MaintenanceRequest request, String mechanicName) {
        String cleanMechanic = (mechanicName != null && !mechanicName.isBlank())
                ? mechanicName.trim()
                : "Дежурный механик";

        Vehicle vehicle = vehicleRepository.findByVin(request.getVehicleVin())
                .orElseThrow(() -> new ResourceNotFoundException("Машина '" + request.getVehicleVin() + "' не найдена"));

        double cost = 0.0;
        String notes = "Vehicle is not maintainable.";
        if (vehicle instanceof Maintainable maintainable) {
            maintainable.performMaintenance();
            cost = maintainable.calculateMaintenanceCost();
            notes = maintainable.getMaintenanceReport();
        }

        request.setStatus(RequestStatus.COMPLETED);
        request.setMechanicName(cleanMechanic);
        request.setMaintenanceCost(cost);
        request.setMaintenanceNotes(notes);
        request.setCompletedAt(LocalDateTime.now());

        requestRepository.update(request);
        return MaintenanceRequestResponseDto.from(request);
    }

    private RequestStatus parseStatus(String status) {
        try {
            return RequestStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Неверный статус заявки. Допустимо: PENDING, COMPLETED");
        }
    }
}
