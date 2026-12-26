package com.school.service;

import java.time.Duration;
import com.school.utility.CachedValue;
import com.school.dto.SchoolForm;
import com.school.entity.School;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.SchoolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Single-school profile (name, address, branding) used on every page and document. */
@Service
public class SchoolService {

    private final SchoolRepository repository;
    private final AuditService auditService;
    private final CachedValue<School> cached;

    public SchoolService(SchoolRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
        this.cached = new CachedValue<>(Duration.ofSeconds(60), () -> repository.findFirstByOrderByIdAsc().orElse(null));
    }

    /** School profile for display, from memory (detached: change it through {@link #update}). */
    public School getSchool() {
        return cached.get();
    }

    @Transactional
    public School update(SchoolForm form) {
        School school = repository.findFirstByOrderByIdAsc()
                .orElseThrow(() -> new ResourceNotFoundException("School profile is missing"));
        school.setName(form.getName().trim());
        school.setBoard(form.getBoard());
        school.setAffiliationNo(form.getAffiliationNo());
        school.setAddress(form.getAddress());
        school.setCity(form.getCity());
        school.setState(form.getState());
        school.setPincode(form.getPincode());
        school.setPhone(form.getPhone());
        school.setEmail(form.getEmail());
        school.setWebsite(form.getWebsite());
        school.setPrincipalName(form.getPrincipalName());
        school.setLogoUrl(form.getLogoUrl());
        cached.invalidate();
        auditService.log("UPDATE", "School", school.getId(), "School profile updated");
        return school;
    }
}
