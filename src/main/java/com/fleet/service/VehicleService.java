package com.fleet.service;

import com.fleet.dto.DiagnosticResultDto;
import com.fleet.dto.FleetStatsDto;
import com.fleet.dto.VehicleRequestDto;
import com.fleet.dto.VehicleResponseDto;
import com.fleet.exception.DuplicateVinException;
import com.fleet.exception.ResourceNotFoundException;
import com.fleet.exception.ValidationException;
import com.fleet.model.Car;
import com.fleet.model.DiagnosticTool;
import com.fleet.model.EngineType;
import com.fleet.model.GPSNavigator;
import com.fleet.model.RequestStatus;
import com.fleet.model.Truck;
import com.fleet.model.Vehicle;
import com.fleet.model.VehicleEfficiencyComparator;
import com.fleet.model.VehiclePriceComparator;
import com.fleet.model.VehicleYearComparator;
import com.fleet.repository.EquipmentRepository;
import com.fleet.repository.MaintenanceRequestRepository;
import com.fleet.repository.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final EquipmentRepository equipmentRepository;
    private final MaintenanceRequestRepository requestRepository;
    private final DiagnosticTool diagnosticTool;

    public VehicleService(VehicleRepository vehicleRepository,
                          EquipmentRepository equipmentRepository,
                          MaintenanceRequestRepository requestRepository,
                          DiagnosticTool diagnosticTool) {
        this.vehicleRepository = vehicleRepository;
        this.equipmentRepository = equipmentRepository;
        this.requestRepository = requestRepository;
        this.diagnosticTool = diagnosticTool;
    }

    public List<VehicleResponseDto> getVehicles(String sort, Double maxPrice, String type) {
        if (maxPrice != null && maxPrice < 0) {
            throw new ValidationException("Максимальная цена не может быть отрицательной");
        }
        if (type != null && !type.isBlank() && !type.equalsIgnoreCase("ALL")
                && !type.equalsIgnoreCase("Car") && !type.equalsIgnoreCase("Truck")) {
            throw new ValidationException("Тип транспорта должен быть Car или Truck");
        }

        List<Vehicle> list = (maxPrice != null)
                ? vehicleRepository.findByMaxPrice(maxPrice)
                : vehicleRepository.findAll();

        if (type != null && !type.isBlank() && !type.equalsIgnoreCase("ALL")) {
            String targetType = type.trim();
            list = list.stream()
                    .filter(v -> v.getType().equalsIgnoreCase(targetType))
                    .toList();
        }

        List<Vehicle> sorted = new ArrayList<>(list);
        Comparator<Vehicle> comparator = resolveComparator(sort);
        sorted.sort(comparator);

        return sorted.stream()
                .map(VehicleResponseDto::from)
                .toList();
    }

    public VehicleResponseDto findByVin(String vin) {
        Vehicle vehicle = getVehicleEntity(vin);
        return VehicleResponseDto.from(vehicle);
    }

    public Vehicle getVehicleEntity(String vin) {
        String cleanVin = normalizeVin(vin);
        return vehicleRepository.findByVin(cleanVin)
                .orElseThrow(() -> new ResourceNotFoundException("Машина с VIN '" + cleanVin + "' не найдена"));
    }

    @Transactional
    public VehicleResponseDto addVehicle(VehicleRequestDto dto) {
        if (dto == null || dto.vin() == null || dto.vin().isBlank()) {
            throw new ValidationException("VIN обязателен для заполнения");
        }
        String vin = normalizeVin(dto.vin());
        if (vehicleRepository.existsByVin(vin)) {
            throw new DuplicateVinException("Машина с VIN '" + vin + "' уже существует");
        }

        Vehicle vehicle = buildValidatedVehicle(vin, dto);
        vehicleRepository.save(vehicle);

        if (dto.equipmentIds() != null && !dto.equipmentIds().isEmpty()) {
            validateEquipmentIds(dto.equipmentIds());
            equipmentRepository.replaceVehicleEquipment(vin, dto.equipmentIds());
            vehicle.setEquipmentList(equipmentRepository.findByVehicleVin(vin));
        }

        return VehicleResponseDto.from(vehicle);
    }

    @Transactional
    public VehicleResponseDto updateVehicle(String vin, VehicleRequestDto dto) {
        String cleanVin = normalizeVin(vin);
        if (!vehicleRepository.existsByVin(cleanVin)) {
            throw new ResourceNotFoundException("Машина с VIN '" + cleanVin + "' не найдена");
        }

        Vehicle updated = buildValidatedVehicle(cleanVin, dto);
        vehicleRepository.update(updated);

        if (dto.equipmentIds() != null) {
            validateEquipmentIds(dto.equipmentIds());
            equipmentRepository.replaceVehicleEquipment(cleanVin, dto.equipmentIds());
        }
        updated.setEquipmentList(equipmentRepository.findByVehicleVin(cleanVin));

        return VehicleResponseDto.from(updated);
    }

    @Transactional
    public void removeVehicle(String vin) {
        String cleanVin = normalizeVin(vin);
        boolean deleted = vehicleRepository.deleteByVin(cleanVin);
        if (!deleted) {
            throw new ResourceNotFoundException("Машина с VIN '" + cleanVin + "' не найдена");
        }
    }

    @Transactional
    public VehicleResponseDto assignEquipment(String vin, List<Long> equipmentIds) {
        Vehicle vehicle = getVehicleEntity(vin);
        List<Long> safeIds = equipmentIds != null ? equipmentIds : List.of();
        validateEquipmentIds(safeIds);
        equipmentRepository.replaceVehicleEquipment(vehicle.getVin(), safeIds);
        vehicle.setEquipmentList(equipmentRepository.findByVehicleVin(vehicle.getVin()));
        return VehicleResponseDto.from(vehicle);
    }

    public DiagnosticResultDto runDiagnostics(String vin) {
        Vehicle vehicle = getVehicleEntity(vin);
        String report = vehicle.runDiagnostics(diagnosticTool);
        return new DiagnosticResultDto(
                vehicle.getVin(),
                vehicle.getBrand() + " " + vehicle.getModel(),
                diagnosticTool.getScannerName(),
                report
        );
    }

    public FleetStatsDto getStats() {
        List<Vehicle> all = vehicleRepository.findAll();
        double totalValue = 0.0;
        Map<String, Long> countByType = new LinkedHashMap<>();
        countByType.put("Car", 0L);
        countByType.put("Truck", 0L);

        for (Vehicle v : all) {
            totalValue += v.getPrice();
            countByType.merge(v.getType(), 1L, Long::sum);
        }

        long pending = requestRepository.countByStatus(RequestStatus.PENDING);
        long completed = requestRepository.countByStatus(RequestStatus.COMPLETED);

        return new FleetStatsDto(all.size(), totalValue, countByType, pending, completed);
    }

    private Vehicle buildValidatedVehicle(String vin, VehicleRequestDto dto) {
        if (dto == null) {
            throw new ValidationException("Тело запроса пусто");
        }
        String type = dto.type() != null ? dto.type().trim() : "";
        if (!type.equalsIgnoreCase("Car") && !type.equalsIgnoreCase("Truck")) {
            throw new ValidationException("Тип машины должен быть 'Car' или 'Truck'");
        }
        if (dto.brand() == null || dto.brand().isBlank()) {
            throw new ValidationException("Бренд обязателен для заполнения");
        }
        if (dto.model() == null || dto.model().isBlank()) {
            throw new ValidationException("Модель обязательна для заполнения");
        }

        int currentMaxYear = Year.now().getValue() + 1;
        if (dto.year() == null || dto.year() < 1886 || dto.year() > currentMaxYear) {
            throw new ValidationException("Год выпуска должен быть в диапазоне 1886–" + currentMaxYear);
        }
        if (dto.price() == null || dto.price() < 0) {
            throw new ValidationException("Цена не может быть отрицательной");
        }
        if (dto.horsepower() == null || dto.horsepower() <= 0) {
            throw new ValidationException("Мощность двигателя должна быть больше 0 л.с.");
        }

        EngineType engineType = EngineType.fromString(dto.engineType());
        if (engineType == EngineType.UNKNOWN) {
            throw new ValidationException("Неверный тип двигателя. Допустимо: GASOLINE, DIESEL, ELECTRIC");
        }

        Vehicle vehicle;
        if (type.equalsIgnoreCase("Car")) {
            int seats = dto.seatingCapacity() != null ? dto.seatingCapacity() : 5;
            if (seats < 1 || seats > 9) {
                throw new ValidationException("Количество мест для Car должно быть от 1 до 9");
            }
            boolean isElectric = Boolean.TRUE.equals(dto.isElectric()) || engineType == EngineType.ELECTRIC;
            vehicle = new Car(vin, dto.brand(), dto.model(), dto.year(), dto.price(),
                    engineType, dto.horsepower(), seats, isElectric);
        } else {
            double payload = dto.payloadCapacity() != null ? dto.payloadCapacity() : 0.0;
            if (payload <= 0) {
                throw new ValidationException("Грузоподъёмность для Truck должна быть больше 0 тонн");
            }
            vehicle = new Truck(vin, dto.brand(), dto.model(), dto.year(), dto.price(),
                    engineType, dto.horsepower(), payload);
        }

        if (dto.gpsModel() != null && !dto.gpsModel().isBlank()) {
            vehicle.setGpsNavigator(new GPSNavigator(dto.gpsModel()));
        }
        return vehicle;
    }

    private void validateEquipmentIds(List<Long> ids) {
        for (Long id : ids) {
            if (id == null || equipmentRepository.findById(id).isEmpty()) {
                throw new ResourceNotFoundException("Оснащение с ID=" + id + " не найдено");
            }
        }
    }

    private Comparator<Vehicle> resolveComparator(String sort) {
        if (sort == null || sort.isBlank()) {
            return Comparator.naturalOrder();
        }
        return switch (sort.toLowerCase(Locale.ROOT)) {
            case "vin" -> Comparator.naturalOrder();
            case "price" -> new VehiclePriceComparator();
            case "year" -> new VehicleYearComparator();
            case "efficiency" -> new VehicleEfficiencyComparator();
            default -> throw new ValidationException("Сортировка должна быть vin, price, year или efficiency");
        };
    }

    private String normalizeVin(String vin) {
        if (vin == null || vin.isBlank()) {
            throw new ValidationException("VIN не может быть пустым");
        }
        return vin.trim().toUpperCase(Locale.ROOT);
    }
}
