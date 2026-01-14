package ru.vasilkov.Course2Application.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.vasilkov.Course2Application.dto.TripDto;
import ru.vasilkov.Course2Application.entity.Trip;
import ru.vasilkov.Course2Application.entity.Vehicle;
import ru.vasilkov.Course2Application.repository.TripRepository;
import ru.vasilkov.Course2Application.repository.VehicleRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class TripServiceImpl implements TripService{

    private final TripRepository tripRepository;
    private final VehicleRepository vehicleRepository;

    @Autowired
    public TripServiceImpl(TripRepository tripRepository,
                              VehicleRepository vehicleRepository) {
        this.tripRepository = tripRepository;
        this.vehicleRepository = vehicleRepository;
    }

    /* ---------- CRUD ---------- */

    public void createTrip(TripDto dto) {
        Vehicle vehicle = vehicleRepository.findById(dto.getVehicleId())
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found"));

        Trip trip = Trip.builder()
                .vehicle(vehicle)
                .tripDate(dto.getTripDate())
                .distanceKm(dto.getDistanceKm())
                .fuelUsedL(dto.getFuelUsedL())
                .build();

        tripRepository.save(trip);
    }

    public List<TripDto> getAllTrips() {
        return tripRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public void updateTrip(Long id, TripDto dto) {
        Trip t = tripRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found"));

        t.setTripDate(dto.getTripDate());
        t.setDistanceKm(dto.getDistanceKm());
        t.setFuelUsedL(dto.getFuelUsedL());

        tripRepository.save(t);
    }

    public void deleteTrip(Long id) {
        tripRepository.deleteById(id);
    }

    public List<Integer> getTripYears() {
        return tripRepository.findYears();
    }

    public BigDecimal calculateFuelEfficiency(int year) {

        // 1. Получаем все «доступные» годы
        List<Integer> yearsWithTrips = tripRepository.findYears();

        // 2. Если выбранный год не в списке, считаем, что данных нет
        if (!yearsWithTrips.contains(year)) {
            return BigDecimal.ZERO;
        }

        // 3. Берём все поездки за выбранный год
        List<Trip> tripsForYear = tripRepository.findByTripDateYear(year);

        BigDecimal fuelSum = tripsForYear.stream()
                .map(Trip::getFuelUsedL)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 2b. Сумма дистанции всех поездок (null → 0)
        BigDecimal distanceSum = tripsForYear.stream()
                .map(Trip::getDistanceKm)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (distanceSum.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return distanceSum.divide(fuelSum, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateFuelEfficiencyForUser(int year, Long userId) {
        List<Vehicle> vehicles = vehicleRepository.findByOwnerId(userId);

        List<Trip> allTrips = new LinkedList<>();
        for (Vehicle vehicle : vehicles) {
            // 1) Все поездки машины
            List<Trip> vehicleTrips = tripRepository.findByVehicleId(vehicle.getId());

            // 2) Только поездки в нужном году
            List<Trip> tripsInYear = vehicleTrips.stream()
                    .filter(t -> t.getTripDate().getYear() == year)
                    .toList();

            // 3) Отсеиваем машины с < 2 поездками
            //if (tripsInYear.size() < 2) continue;

            allTrips.addAll(tripsInYear);
        }

        BigDecimal fuelSum = allTrips.stream()
                .map(Trip::getFuelUsedL)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal distanceSum = allTrips.stream()
                .map(Trip::getDistanceKm)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (distanceSum.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return distanceSum.divide(fuelSum, 2, RoundingMode.HALF_UP);
    }

    /* ---------- Доп. методы ---------- */

    public List<TripDto> findByVehicleId(Long vehicleId) {
        return tripRepository.findByVehicleId(vehicleId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Optional<TripDto> findById(Long tripId) {
        return tripRepository.findById(tripId)
                .map(this::toDto);
    }

    public List<Integer> getTripYearsById(Long userId) {
        List<Vehicle> vehicles = vehicleRepository.findByOwnerId(userId);

        List<Trip> allTrips = new LinkedList<>();
        for (Vehicle vehicle : vehicles) {
            List<Trip> vehicleTrips = tripRepository.findByVehicleId(vehicle.getId());
            allTrips.addAll(vehicleTrips);
        }

        return allTrips.stream()
                .map(Trip::getTripDate)
                .map(LocalDate::getYear)
                .distinct()
                .sorted()
                .toList();
    }

    /* ---------- Вспомогательные ---------- */

    private TripDto toDto(Trip t) {
        return TripDto.builder()
                .id(t.getId())
                .vehicleId(t.getVehicle().getId())
                .tripDate(t.getTripDate())
                .distanceKm(t.getDistanceKm())
                .fuelUsedL(t.getFuelUsedL())
                .build();
    }
}
