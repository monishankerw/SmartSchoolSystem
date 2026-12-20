package com.school.mapper;

import com.school.dto.FeeStructureForm;
import com.school.entity.FeeStructure;
import org.springframework.stereotype.Component;

@Component
public class FeeMapper {

    public FeeStructureForm toForm(FeeStructure f) {
        FeeStructureForm form = new FeeStructureForm();
        form.setId(f.getId());
        form.setClassId(f.getSchoolClass().getId());
        form.setAcademicYearId(f.getAcademicYear().getId());
        form.setFeeType(f.getFeeType());
        form.setAmount(f.getAmount());
        form.setDueDate(f.getDueDate());
        form.setDescription(f.getDescription());
        return form;
    }
}
