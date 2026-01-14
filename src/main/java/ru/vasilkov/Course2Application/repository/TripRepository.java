package ru.vasilkov.Course2Application.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.vasilkov.Course2Application.entity.Trip;

import java.util.List;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {
    @Query("SELECT YEAR(t.tripDate) FROM Trip t GROUP BY YEAR(t.tripDate)") //HAVING COUNT(t) >= 2
    List<Integer> findYears();

    @Query("SELECT t FROM Trip t WHERE YEAR(t.tripDate) = :year")
    List<Trip> findByTripDateYear(@Param("year") int year);

    List<Trip> findByVehicleId(Long vehicleId);
}