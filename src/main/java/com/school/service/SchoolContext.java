package com.school.service;

import com.school.entity.School;
import com.school.exception.BusinessException;
import com.school.repository.SchoolRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Resolves the school (tenant) of the current request. The application currently runs one school per deployment,
 * so this returns that school; the email module stores and filters every row by this id, so it already isolates data
 * when more schools are added (only this class has to change to resolve the school from the user or host name).
 */
@Component
public class SchoolContext {

    private final SchoolRepository schoolRepository;
    /** The id never changes once the school exists. */
    private volatile Long schoolId;

    public SchoolContext(SchoolRepository schoolRepository) {
        this.schoolRepository = schoolRepository;
    }

    public Long currentSchoolId() {
        Long id = schoolId;
        if (id == null) {
            id = currentSchool().getId();
            schoolId = id;
        }
        return id;
    }

    @Transactional(readOnly = true)
    public School currentSchool() {
        return schoolRepository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new BusinessException("School profile is missing"));
    }

    @Transactional(readOnly = true)
    public School school(Long schoolId) {
        return schoolRepository.findById(schoolId)
                .orElseThrow(() -> new BusinessException("School " + schoolId + " not found"));
    }
}
