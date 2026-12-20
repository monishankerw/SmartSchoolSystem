package com.school.mapper;

import com.school.dto.StudentForm;
import com.school.entity.Admission;
import com.school.entity.Parent;
import com.school.entity.Student;
import org.springframework.stereotype.Component;

/** Copies between the student admission form and the Student / Parent / Admission entities. */
@Component
public class StudentMapper {

    public StudentForm toForm(Student s, Admission admission) {
        StudentForm f = new StudentForm();
        f.setId(s.getId());
        f.setAdmissionNo(s.getAdmissionNo());
        f.setFirstName(s.getFirstName());
        f.setLastName(s.getLastName());
        f.setDateOfBirth(s.getDateOfBirth());
        f.setGender(s.getGender());
        f.setBloodGroup(s.getBloodGroup());
        f.setPhone(s.getPhone());
        f.setEmail(s.getEmail());
        f.setAddress(s.getAddress());
        f.setCity(s.getCity());
        f.setState(s.getState());
        f.setPincode(s.getPincode());
        f.setAdmissionDate(s.getAdmissionDate());
        f.setSectionId(s.getSection() != null ? s.getSection().getId() : null);
        f.setRollNumber(s.getRollNumber());
        f.setStatus(s.getStatus());
        f.setPhotoUrl(s.getPhotoUrl());
        Parent p = s.getParent();
        if (p != null) {
            f.setFatherName(p.getFatherName());
            f.setMotherName(p.getMotherName());
            f.setGuardianName(p.getGuardianName());
            f.setParentPhone(p.getPrimaryPhone());
            f.setParentSecondaryPhone(p.getSecondaryPhone());
            f.setParentEmail(p.getEmail());
            f.setParentOccupation(p.getOccupation());
        }
        if (admission != null) {
            f.setPreviousSchool(admission.getPreviousSchool());
            f.setRemarks(admission.getRemarks());
        }
        return f;
    }

    public void updateStudent(StudentForm f, Student s) {
        s.setFirstName(f.getFirstName().trim());
        s.setLastName(trim(f.getLastName()));
        s.setDateOfBirth(f.getDateOfBirth());
        s.setGender(f.getGender());
        s.setBloodGroup(trim(f.getBloodGroup()));
        s.setPhone(trim(f.getPhone()));
        s.setEmail(trim(f.getEmail()));
        s.setAddress(trim(f.getAddress()));
        s.setCity(trim(f.getCity()));
        s.setState(trim(f.getState()));
        s.setPincode(trim(f.getPincode()));
        s.setAdmissionDate(f.getAdmissionDate());
        s.setRollNumber(f.getRollNumber());
        s.setStatus(f.getStatus());
        s.setPhotoUrl(trim(f.getPhotoUrl()));
    }

    public void updateParent(StudentForm f, Parent p) {
        p.setFatherName(trim(f.getFatherName()));
        p.setMotherName(trim(f.getMotherName()));
        p.setGuardianName(trim(f.getGuardianName()));
        p.setPrimaryPhone(f.getParentPhone().trim());
        p.setSecondaryPhone(trim(f.getParentSecondaryPhone()));
        p.setEmail(trim(f.getParentEmail()));
        p.setOccupation(trim(f.getParentOccupation()));
        if (p.getAddress() == null) {
            p.setAddress(trim(f.getAddress()));
        }
    }

    private static String trim(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
