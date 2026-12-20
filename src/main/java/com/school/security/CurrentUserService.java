package com.school.security;

import com.school.entity.User;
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
        return principal().map(SecurityUser::getUsername).orElse("system");
    }

    /** Managed reference to the current user (no SELECT is issued until a property is read). */
    public User currentUserReference() {
        return principal().map(p -> userRepository.getReferenceById(p.getId())).orElse(null);
    }

    public User requireCurrentUser() {
        Long id = principal().map(SecurityUser::getId)
                .orElseThrow(() -> new ResourceNotFoundException("No authenticated user"));
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
