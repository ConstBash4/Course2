package ru.vasilkov.Course2Application.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleDto {
    private Long id;
    private Long ownerId;
    private String model;
    private BigDecimal capacityTons;
    private BigDecimal fuelEfficiency; // L/100 km
}
