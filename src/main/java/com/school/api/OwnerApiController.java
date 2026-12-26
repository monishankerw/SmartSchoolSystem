package com.school.api;

import com.school.dto.*;
import com.school.dto.ApiModels.*;
import com.school.entity.*;
import com.school.entity.enums.*;
import com.school.service.*;
import com.school.tenancy.OwnerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** The platform owner lists, adds, pauses and resumes schools. Sign in with X-School-Code: OWNER. */
@RestController
@RequestMapping("/api/owner/schools")
@PreAuthorize("hasRole('OWNER')")
public class OwnerApiController {

    private final OwnerService owner;

    public OwnerApiController(OwnerService owner) {
        this.owner = owner;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<OwnerService.Row> list() {
        return owner.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LoginView add(@Valid @RequestBody SchoolRegistrationForm form) {
        OwnerService.NewSchool s = owner.add(form);
        return new LoginView(s.code(), s.adminUsername(), s.temporaryPassword());
    }

    @PostMapping("/{id}/pause")
    public ResponseEntity<Void> pause(@PathVariable Long id) {
        owner.setActive(id, false);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/resume")
    public ResponseEntity<Void> resume(@PathVariable Long id) {
        owner.setActive(id, true);
        return ResponseEntity.noContent().build();
    }
}
