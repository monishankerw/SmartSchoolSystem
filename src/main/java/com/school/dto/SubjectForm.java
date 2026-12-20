package com.school.dto;

import com.school.entity.enums.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class SubjectForm {

    private Long id;

    @NotBlank(message = "Subject name is required")
    @Size(max = 80)
    private String name;

    @NotBlank(message = "Subject code is required")
    @Size(max = 20)
    @Pattern(regexp = "^[A-Za-z0-9-]+$", message = "Code may contain letters, digits and hyphen")
    private String code;

    @NotNull(message = "Class is required")
    private Long classId;

    @NotNull
    @DecimalMin(value = "1")
    @DecimalMax(value = "1000")
    private BigDecimal maxMarks = new BigDecimal("100");

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal passMarks = new BigDecimal("33");

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public BigDecimal getMaxMarks() {
        return maxMarks;
    }

    public void setMaxMarks(BigDecimal maxMarks) {
        this.maxMarks = maxMarks;
    }

    public BigDecimal getPassMarks() {
        return passMarks;
    }

    public void setPassMarks(BigDecimal passMarks) {
        this.passMarks = passMarks;
    }
}
