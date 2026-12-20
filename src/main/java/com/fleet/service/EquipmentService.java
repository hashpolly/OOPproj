package com.fleet.service;

import com.fleet.dto.EquipmentDto;
import com.fleet.exception.DuplicateResourceException;
import com.fleet.exception.ResourceNotFoundException;
import com.fleet.exception.ValidationException;
import com.fleet.model.Equipment;
import com.fleet.repository.EquipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;

    public EquipmentService(EquipmentRepository equipmentRepository) {
        this.equipmentRepository = equipmentRepository;
    }

    public List<EquipmentDto> getAllEquipment() {
        return equipmentRepository.findAll().stream()
                .map(EquipmentDto::from)
                .toList();
    }

    @Transactional
    public EquipmentDto addEquipment(EquipmentDto dto) {
        if (dto == null || dto.name() == null || dto.name().isBlank()) {
            throw new ValidationException("Название оснащения обязательно");
        }
        String name = dto.name().trim();
        if (equipmentRepository.findByName(name).isPresent()) {
            throw new DuplicateResourceException("Оснащение '" + name + "' уже существует");
        }
        Equipment saved = equipmentRepository.save(new Equipment(null, name, dto.description()));
        return EquipmentDto.from(saved);
    }

    @Transactional
    public void deleteEquipment(Long id) {
        boolean deleted = equipmentRepository.deleteById(id);
        if (!deleted) {
            throw new ResourceNotFoundException("Оснащение с ID=" + id + " не найдено");
        }
    }
}
