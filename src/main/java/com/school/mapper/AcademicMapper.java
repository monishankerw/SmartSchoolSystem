package com.school.mapper;

import com.school.dto.SchoolClassForm;
import com.school.dto.SectionForm;
import com.school.dto.SubjectForm;
import com.school.entity.SchoolClass;
import com.school.entity.Section;
import com.school.entity.Subject;
import org.springframework.stereotype.Component;

@Component
public class AcademicMapper {

    public SchoolClassForm toForm(SchoolClass c) {
        SchoolClassForm f = new SchoolClassForm();
        f.setId(c.getId());
        f.setName(c.getName());
        f.setNumericLevel(c.getNumericLevel());
        f.setDescription(c.getDescription());
        return f;
    }

    public SectionForm toForm(Section s) {
        SectionForm f = new SectionForm();
        f.setId(s.getId());
        f.setName(s.getName());
        f.setClassId(s.getSchoolClass().getId());
        f.setClassTeacherId(s.getClassTeacher() != null ? s.getClassTeacher().getId() : null);
        f.setCapacity(s.getCapacity());
        f.setRoomNo(s.getRoomNo());
        return f;
    }

    public SubjectForm toForm(Subject s) {
        SubjectForm f = new SubjectForm();
        f.setId(s.getId());
        f.setName(s.getName());
        f.setCode(s.getCode());
        f.setClassId(s.getSchoolClass().getId());
        f.setMaxMarks(s.getMaxMarks());
        f.setPassMarks(s.getPassMarks());
        return f;
    }
}
