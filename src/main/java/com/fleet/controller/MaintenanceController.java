package com.fleet.controller;

import com.fleet.dto.MaintenanceRequestCreateDto;
import com.fleet.dto.MaintenanceRequestResponseDto;
import com.fleet.dto.ProcessRequestDto;
import com.fleet.service.MaintenanceService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    public MaintenanceController(MaintenanceService maintenanceService) {
        this.maintenanceService = maintenanceService;
    }

    @GetMapping
    public List<MaintenanceRequestResponseDto> getRequests(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String vin) {
        return maintenanceService.getRequests(status, vin);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceRequestResponseDto submitRequest(@RequestBody MaintenanceRequestCreateDto dto) {
        return maintenanceService.submitRequest(dto);
    }

    @PostMapping("/process-next")
    public MaintenanceRequestResponseDto processNext(@RequestBody(required = false) ProcessRequestDto dto) {
        String mechanicName = dto != null ? dto.mechanicName() : null;
        return maintenanceService.processNextRequest(mechanicName);
    }

    @PostMapping("/{id}/complete")
    public MaintenanceRequestResponseDto completeRequest(
            @PathVariable Long id,
            @RequestBody(required = false) ProcessRequestDto dto) {
        String mechanicName = dto != null ? dto.mechanicName() : null;
        return maintenanceService.completeRequest(id, mechanicName);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRequest(@PathVariable Long id) {
        maintenanceService.deleteRequest(id);
    }
}
