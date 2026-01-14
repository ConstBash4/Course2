package ru.vasilkov.Course2Application.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "vehicles")
@Builder
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "vehicle_id")
    private Long id;

    @Column(nullable = false, length = 50)
    private String model;

    @Column(name = "capacity_tons", nullable = false, precision = 4, scale = 1)
    private BigDecimal capacityTons;

    @Column(name = "fuel_efficiency", nullable = false, precision = 5, scale = 2)
    private BigDecimal fuelEfficiency;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id",
            foreignKey = @ForeignKey(name = "fk_vehicle_user"))
    private User owner;

    @OneToMany(mappedBy = "vehicle",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<Trip> trips;
}
