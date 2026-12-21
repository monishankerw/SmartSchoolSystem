package com.school.service;

import com.school.dto.PasswordChangeForm;
import com.school.dto.UserForm;
import com.school.entity.Role;
import com.school.entity.User;
import com.school.entity.enums.RoleName;
import com.school.exception.BusinessException;
import com.school.exception.DuplicateResourceException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.RoleRepository;
import com.school.repository.UserRepository;
import com.school.security.CurrentUserService;
import com.school.security.PasswordPolicy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder,
                       CurrentUserService currentUserService, AuditService auditService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public Page<User> search(String q, Pageable pageable) {
        return userRepository.search(q, pageable);
    }

    @Transactional(readOnly = true)
    public User get(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    @Transactional(readOnly = true)
    public List<Role> allRoles() {
        return roleRepository.findAllByOrderByNameAsc();
    }

    @Transactional
    public User save(UserForm form) {
        boolean creating = form.getId() == null;
        String username = form.getUsername().trim();
        String email = StringUtils.hasText(form.getEmail()) ? form.getEmail().trim() : null;

        User user = creating ? new User() : get(form.getId());
        if (creating && userRepository.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateResourceException("Username '" + username + "' is already taken.");
        }
        if (email != null && (creating ? userRepository.existsByEmailIgnoreCase(email)
                : userRepository.existsByEmailIgnoreCaseAndIdNot(email, form.getId()))) {
            throw new DuplicateResourceException("Email '" + email + "' is already used by another account.");
        }
        List<Role> roles = roleRepository.findByNameIn(form.getRoles());
        if (roles.isEmpty() || roles.size() != form.getRoles().size()) {
            throw new BusinessException("Select valid roles.");
        }
        boolean editingSelf = !creating && currentUserService.principal()
                .map(p -> Objects.equals(p.getId(), form.getId())).orElse(false);
        if (editingSelf && (!form.isEnabled()
                || roles.stream().noneMatch(r -> r.getName().equals(RoleName.ADMIN.authority())))) {
            throw new BusinessException("You cannot disable your own account or remove your own administrator role.");
        }

        if (creating) {
            user.setUsername(username);
            PasswordPolicy.require(form.getPassword());
            user.setPassword(passwordEncoder.encode(form.getPassword()));
        } else if (StringUtils.hasText(form.getPassword())) {
            PasswordPolicy.require(form.getPassword());
            user.setPassword(passwordEncoder.encode(form.getPassword()));
        }
        user.setFullName(form.getFullName().trim());
        if (!java.util.Objects.equals(email == null ? null : email.toLowerCase(),
                user.getEmail() == null ? null : user.getEmail().toLowerCase())) {
            user.setEmailVerified(false);   // a new address must be verified again
        }
        user.setEmail(email);
        user.setPhone(StringUtils.hasText(form.getPhone()) ? form.getPhone().trim() : null);
        user.setEnabled(form.isEnabled());
        user.setRoles(new HashSet<>(roles));
        User saved = userRepository.save(user);
        auditService.log(creating ? "CREATE" : "UPDATE", "User", saved.getId(),
                "User " + saved.getUsername() + " roles=" + form.getRoles());
        return saved;
    }

    /** Creates a login for a person record (student, parent, employee) with a generated temporary password. */
    @Transactional
    public User createLinkedAccount(String preferredUsername, String fullName, String email, RoleName role,
                                    String temporaryPassword) {
        String username = uniqueUsername(preferredUsername);
        Role r = roleRepository.findByName(role.authority())
                .orElseThrow(() -> new IllegalStateException("Missing role " + role));
        User user = new User();
        user.setUsername(username);
        user.setFullName(fullName);
        user.setEmail(StringUtils.hasText(email) && !userRepository.existsByEmailIgnoreCase(email) ? email : null);
        user.setPassword(passwordEncoder.encode(temporaryPassword));
        user.setEnabled(true);
        user.setRoles(new HashSet<>(List.of(r)));
        User saved = userRepository.save(user);
        auditService.log("CREATE", "User", saved.getId(), "Portal account " + username + " (" + role + ")");
        return saved;
    }

    @Transactional
    public void changeOwnPassword(PasswordChangeForm form) {
        if (!form.getNewPassword().equals(form.getConfirmPassword())) {
            throw new BusinessException("New password and confirmation do not match.");
        }
        User user = currentUserService.requireCurrentUser();
        if (!passwordEncoder.matches(form.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException("Current password is incorrect.");
        }
        user.setPassword(passwordEncoder.encode(form.getNewPassword()));
        auditService.log("PASSWORD_CHANGE", "User", user.getId(), "Password changed by user");
    }

    @Transactional
    public void toggleEnabled(Long id) {
        boolean self = currentUserService.principal().map(p -> p.getId().equals(id)).orElse(false);
        if (self) {
            throw new BusinessException("You cannot disable your own account.");
        }
        User user = get(id);
        user.setEnabled(!user.isEnabled());
        auditService.log(user.isEnabled() ? "ENABLE" : "DISABLE", "User", id, user.getUsername());
    }

    /** Creates a self-registered portal account with the user's chosen username and password. */
    @Transactional
    public User createSelfRegisteredAccount(String username, String fullName, String email, RoleName role, String password) {
        String name = username.trim();
        if (userRepository.existsByUsernameIgnoreCase(name)) {
            throw new DuplicateResourceException("Username '" + name + "' is already taken.");
        }
        String mail = StringUtils.hasText(email) ? email.trim() : null;
        if (mail != null && userRepository.existsByEmailIgnoreCase(mail)) {
            throw new DuplicateResourceException("This email address is already used by another account.");
        }
        PasswordPolicy.require(password);
        Role r = roleRepository.findByName(role.authority())
                .orElseThrow(() -> new IllegalStateException("Missing role " + role));
        User user = new User();
        user.setUsername(name);
        user.setFullName(fullName);
        user.setEmail(mail);
        user.setPassword(passwordEncoder.encode(password));
        user.setEnabled(true);
        user.setRoles(new HashSet<>(List.of(r)));
        return userRepository.save(user);
    }

    private String uniqueUsername(String preferred) {
        String base = preferred.toLowerCase().replaceAll("[^a-z0-9._-]", "");
        if (base.length() < 3) {
            base = "user" + base;
        }
        String candidate = base;
        int i = 1;
        while (userRepository.existsByUsernameIgnoreCase(candidate)) {
            candidate = base + i++;
        }
        return candidate;
    }
}
