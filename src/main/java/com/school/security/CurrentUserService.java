package com.school.security;

import com.school.entity.User;
import com.school.exception.BusinessException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Access to the authenticated user from service code. */
@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<SecurityUser> principal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof SecurityUser user) {
            return Optional.of(user);
        }
        return Optional.empty();
    }

    public String username() {
        return principal().map(CurrentUserService::nameForRecords).orElse("system");
    }

    /** A school may have its own user called "owner", so the platform's owner is marked. Columns hold 60 characters. */
    private static String nameForRecords(SecurityUser p) {
        if (!p.isVisiting()) {
            return p.getUsername();
        }
        String name = p.getUsername();
        return name.substring(0, Math.min(name.length(), 43)) + " (platform owner)";
    }

    /**
     * Managed reference to the current user (no SELECT is issued until a property is read). Null while the owner works in
     * a school: that account is not visible there, so a record pointing to it could not be opened afterwards. The audit log
     * says who it was.
     */
    public User currentUserReference() {
        return principal().filter(p -> !p.isVisiting()).map(p -> userRepository.getReferenceById(p.getId())).orElse(null);
    }

    public User requireCurrentUser() {
        if (principal().map(SecurityUser::isVisiting).orElse(false)) {
            throw new BusinessException("Go back to all institutes to see or change your own account.");
        }
        Long id = principal().map(SecurityUser::getId)
                .orElseThrow(() -> new ResourceNotFoundException("No authenticated user"));
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
