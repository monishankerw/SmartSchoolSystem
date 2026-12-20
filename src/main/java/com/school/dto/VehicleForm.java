package com.school.dto;

import com.school.entity.enums.VehicleType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

public class VehicleForm {

    private Long id;

    /** Indian registration such as DL1PC1234 (spaces and hyphens are stripped by the setter). */
    @NotBlank(message = "Registration number is required")
    @Pattern(regexp = "^$|^[A-Z]{2}[0-9]{1,2}[A-Z]{0,3}[0-9]{4}$", message = "Enter a registration number like DL1PC1234")
    private String registrationNumber;

    @NotNull(message = "Vehicle type is required")
    private VehicleType vehicleType = VehicleType.BUS;

    @Size(max = 80)
    private String model;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be between 1 and 100")
    @Max(value = 100, message = "Capacity must be between 1 and 100")
    private Integer capacity;

    @NotBlank(message = "Driver name is required")
    @Size(max = 120)
    private String driverName;

    @NotBlank(message = "Driver phone is required")
    @Pattern(regexp = "^$|^[6-9][0-9]{9}$", message = "Enter a valid 10-digit mobile number")
    private String driverPhone;

    @Size(max = 30)
    @Pattern(regexp = "^$|^[A-Za-z0-9 -]+$", message = "Licence number may contain letters, digits, spaces and -")
    private String driverLicenseNo;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate insuranceExpiry;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate fitnessExpiry;

    private boolean active = true;

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber == null ? null
                : registrationNumber.replaceAll("[\\s-]", "").toUpperCase();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(VehicleType vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getDriverPhone() {
        return driverPhone;
    }

    public void setDriverPhone(String driverPhone) {
        this.driverPhone = driverPhone;
    }

    public String getDriverLicenseNo() {
        return driverLicenseNo;
    }

    public void setDriverLicenseNo(String driverLicenseNo) {
        this.driverLicenseNo = driverLicenseNo;
    }

    public LocalDate getInsuranceExpiry() {
        return insuranceExpiry;
    }

    public void setInsuranceExpiry(LocalDate insuranceExpiry) {
        this.insuranceExpiry = insuranceExpiry;
    }

    public LocalDate getFitnessExpiry() {
        return fitnessExpiry;
    }

    public void setFitnessExpiry(LocalDate fitnessExpiry) {
        this.fitnessExpiry = fitnessExpiry;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
