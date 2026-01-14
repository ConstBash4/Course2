package ru.vasilkov.Course2Application.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.vasilkov.Course2Application.dto.VehicleDto;
import ru.vasilkov.Course2Application.entity.User;
import ru.vasilkov.Course2Application.entity.Vehicle;
import ru.vasilkov.Course2Application.repository.VehicleRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VehicleServiceImpl implements VehicleService {

    private final VehicleRepository vehicleRepository;

    @Autowired
    public VehicleServiceImpl(VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }
    /* ---------- CRUD ---------- */

    public void createVehicle(VehicleDto dto) {
        User user = new User();
        user.setId(dto.getOwnerId());
        Vehicle v = Vehicle.builder()
                .owner(user)
                .model(dto.getModel())
                .capacityTons(dto.getCapacityTons())
                .fuelEfficiency(dto.getFuelEfficiency())
                .build();
        vehicleRepository.save(v);
    }

    public List<VehicleDto> getAllVehicles() {
        return vehicleRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<VehicleDto> getVehiclesByUserId(Long userId) {
        return vehicleRepository.findByOwnerId(userId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public void updateVehicle(Long id, VehicleDto dto) {
        Vehicle v = vehicleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));
        v.setModel(dto.getModel());
        v.setCapacityTons(dto.getCapacityTons());
        v.setFuelEfficiency(dto.getFuelEfficiency());
        vehicleRepository.save(v);
    }

    public void deleteVehicle(Long id) {
        vehicleRepository.deleteById(id); // FK ON DELETE CASCADE удалит связанные поездки
    }

    /* ---------- Доп. методы ---------- */

    public Optional<VehicleDto> findById(Long vehicleId) {
        return vehicleRepository.findById(vehicleId)
                .map(this::toDto);
    }

    /* ---------- Вспомогательные ---------- */

    private VehicleDto toDto(Vehicle v) {
        return VehicleDto.builder()
                .id(v.getId())
                .ownerId(v.getOwner().getId())
                .model(v.getModel())
                .capacityTons(v.getCapacityTons())
                .fuelEfficiency(v.getFuelEfficiency())
                .build();
    }
}
