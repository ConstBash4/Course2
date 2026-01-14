package ru.vasilkov.Course2Application.service;

import ru.vasilkov.Course2Application.dto.TripDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface TripService {
    void createTrip(TripDto dto);
    List<TripDto> getAllTrips();
    void updateTrip(Long id, TripDto dto);
    void deleteTrip(Long id);
    BigDecimal calculateFuelEfficiency(int year);
    BigDecimal calculateFuelEfficiencyForUser(int year, Long userId);
    List<TripDto> findByVehicleId(Long vehicleId);
    Optional<TripDto> findById(Long tripId);
    List<Integer> getTripYears();
    List<Integer> getTripYearsById(Long userId);
}
