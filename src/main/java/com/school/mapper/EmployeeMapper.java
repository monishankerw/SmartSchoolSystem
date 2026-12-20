package com.school.mapper;

import com.school.dto.EmployeeForm;
import com.school.entity.Employee;
import com.school.entity.Teacher;
import org.springframework.stereotype.Component;

/** Copies between the employee form and the Employee / Teacher entities. */
@Component
public class EmployeeMapper {

    public EmployeeForm toForm(Employee e, Teacher teacher) {
        EmployeeForm f = new EmployeeForm();
        f.setId(e.getId());
        f.setEmployeeCode(e.getEmployeeCode());
        f.setFirstName(e.getFirstName());
        f.setLastName(e.getLastName());
        f.setGender(e.getGender());
        f.setDateOfBirth(e.getDateOfBirth());
        f.setPhone(e.getPhone());
        f.setEmail(e.getEmail());
        f.setAddress(e.getAddress());
        f.setDesignation(e.getDesignation());
        f.setDepartment(e.getDepartment());
        f.setEmployeeType(e.getEmployeeType());
        f.setJoiningDate(e.getJoiningDate());
        f.setStatus(e.getStatus());
        if (teacher != null) {
            f.setQualification(teacher.getQualification());
            f.setSpecialization(teacher.getSpecialization());
            f.setExperienceYears(teacher.getExperienceYears());
        }
        return f;
    }

    /** Copies everything except the employee code, which the service resolves. */
    public void updateEmployee(EmployeeForm f, Employee e) {
        e.setFirstName(f.getFirstName().trim());
        e.setLastName(trim(f.getLastName()));
        e.setGender(f.getGender());
        e.setDateOfBirth(f.getDateOfBirth());
        e.setPhone(f.getPhone().trim());
        e.setEmail(trim(f.getEmail()) == null ? null : f.getEmail().trim().toLowerCase());
        e.setAddress(trim(f.getAddress()));
        e.setDesignation(f.getDesignation().trim());
        e.setDepartment(trim(f.getDepartment()));
        e.setEmployeeType(f.getEmployeeType());
        e.setJoiningDate(f.getJoiningDate());
        e.setStatus(f.getStatus());
    }

    public void updateTeacher(EmployeeForm f, Teacher t) {
        t.setQualification(trim(f.getQualification()));
        t.setSpecialization(trim(f.getSpecialization()));
        t.setExperienceYears(f.getExperienceYears());
    }

    private static String trim(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
