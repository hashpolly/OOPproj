package com.fleet.controller;

import com.fleet.dto.DiagnosticResultDto;
import com.fleet.dto.EquipmentAssignmentDto;
import com.fleet.dto.FleetStatsDto;
import com.fleet.dto.VehicleRequestDto;
import com.fleet.dto.VehicleResponseDto;
import com.fleet.service.VehicleService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public List<VehicleResponseDto> getVehicles(
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String type) {
        return vehicleService.getVehicles(sort, maxPrice, type);
    }

    @GetMapping("/stats")
    public FleetStatsDto getStats() {
        return vehicleService.getStats();
    }

    @GetMapping("/{vin}")
    public VehicleResponseDto getByVin(@PathVariable String vin) {
        return vehicleService.findByVin(vin);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleResponseDto createVehicle(@RequestBody VehicleRequestDto dto) {
        return vehicleService.addVehicle(dto);
    }

    @PutMapping("/{vin}")
    public VehicleResponseDto updateVehicle(@PathVariable String vin, @RequestBody VehicleRequestDto dto) {
        return vehicleService.updateVehicle(vin, dto);
    }

    @DeleteMapping("/{vin}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteVehicle(@PathVariable String vin) {
        vehicleService.removeVehicle(vin);
    }

    @PutMapping("/{vin}/equipment")
    public VehicleResponseDto assignEquipment(
            @PathVariable String vin,
            @RequestBody(required = false) EquipmentAssignmentDto dto) {
        List<Long> ids = dto != null && dto.equipmentIds() != null ? dto.equipmentIds() : List.of();
        return vehicleService.assignEquipment(vin, ids);
    }

    @PostMapping("/{vin}/diagnostics")
    public DiagnosticResultDto runDiagnostics(@PathVariable String vin) {
        return vehicleService.runDiagnostics(vin);
    }
}
