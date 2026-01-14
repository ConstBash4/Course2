package ru.vasilkov.Course2Application.service;

import ru.vasilkov.Course2Application.dto.VehicleDto;

import java.util.List;
import java.util.Optional;

public interface VehicleService {
    void createVehicle(VehicleDto dto);
    List<VehicleDto> getAllVehicles();
    void updateVehicle(Long id, VehicleDto dto);
    void deleteVehicle(Long id);
    List<VehicleDto> getVehiclesByUserId(Long userId);
    Optional<VehicleDto> findById(Long vehicleId);
}
