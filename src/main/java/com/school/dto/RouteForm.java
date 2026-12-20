package com.school.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class RouteForm {

    private Long id;

    @NotBlank(message = "Route code is required")
    @Size(max = 20)
    @Pattern(regexp = "^$|^[A-Za-z0-9-]+$", message = "Route code may contain letters, digits and -")
    private String routeCode;

    @NotBlank(message = "Route name is required")
    @Size(max = 120)
    private String name;

    @NotBlank(message = "Start point is required")
    @Size(max = 120)
    private String startPoint;

    @NotBlank(message = "End point is required")
    @Size(max = 120)
    private String endPoint;

    @Size(max = 1000)
    private String stops;

    @DecimalMin(value = "0.0", message = "Distance cannot be negative")
    @DecimalMax(value = "999.99")
    @Digits(integer = 4, fraction = 2)
    private BigDecimal distanceKm;

    @NotNull(message = "Monthly fee is required")
    @DecimalMin(value = "0.00", message = "Fee cannot be negative")
    @Digits(integer = 8, fraction = 2)
    private BigDecimal monthlyFee;

    private Long vehicleId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRouteCode() {
        return routeCode;
    }

    public void setRouteCode(String routeCode) {
        this.routeCode = routeCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStartPoint() {
        return startPoint;
    }

    public void setStartPoint(String startPoint) {
        this.startPoint = startPoint;
    }

    public String getEndPoint() {
        return endPoint;
    }

    public void setEndPoint(String endPoint) {
        this.endPoint = endPoint;
    }

    public String getStops() {
        return stops;
    }

    public void setStops(String stops) {
        this.stops = stops;
    }

    public BigDecimal getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(BigDecimal distanceKm) {
        this.distanceKm = distanceKm;
    }

    public BigDecimal getMonthlyFee() {
        return monthlyFee;
    }

    public void setMonthlyFee(BigDecimal monthlyFee) {
        this.monthlyFee = monthlyFee;
    }

    public Long getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(Long vehicleId) {
        this.vehicleId = vehicleId;
    }
}
