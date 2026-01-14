package ru.vasilkov.Course2Application.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "trips")
@Builder
public class Trip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "trip_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_trip_vehicle"))
    private Vehicle vehicle;

    @Column(name = "trip_date", nullable = false)
    private LocalDate tripDate;

    // DECIMAL(7,2)
    @Column(name = "distance_km", nullable = false, precision = 7, scale = 2)
    private BigDecimal distanceKm;

    // DECIMAL(6,2) – nullable
    @Column(name = "fuel_used_l", precision = 6, scale = 2)
    private BigDecimal fuelUsedL;
}
