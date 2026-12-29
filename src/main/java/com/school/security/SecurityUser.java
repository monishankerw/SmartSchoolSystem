package com.school.security;

import com.school.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import java.util.List;

/** Authenticated principal stored in the HTTP session. Holds only immutable, serializable data. */
public class SecurityUser implements UserDetails, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long id;
    private final Long schoolId;
    private final String username;
    private final String password;
    private final String fullName;
    private final boolean enabled;
    private final List<SimpleGrantedAuthority> authorities;
    /** Set while the owner works inside a school: the owner's own sign-in, to go back to. */
    private final SecurityUser owner;

    public SecurityUser(User user) {
        this.id = user.getId();
        this.schoolId = user.getSchoolId();
        this.username = user.getUsername();
        this.password = user.getPassword();
        this.fullName = user.getFullName();
        this.enabled = user.isEnabled();
        this.authorities = user.getRoles().stream().map(r -> new SimpleGrantedAuthority(r.getName())).toList();
        this.owner = null;
    }

    private SecurityUser(SecurityUser owner, Long schoolId) {
        this.id = owner.id;
        this.schoolId = schoolId;
        this.username = owner.username;
        this.password = null;
        this.fullName = owner.fullName;
        this.enabled = owner.enabled;
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
        this.owner = owner;
    }

    /** The owner as administrator of one school. Not an OWNER meanwhile, so the two sets of pages never mix. */
    public SecurityUser visiting(Long visitedSchoolId) {
        if (!hasRole("OWNER")) {
            throw new IllegalStateException("Only the owner can open a school");
        }
        return new SecurityUser(this, visitedSchoolId);
    }

    /** The account itself belongs to no school then: records of the school must not point to it. */
    public boolean isVisiting() {
        return owner != null;
    }

    public SecurityUser getOwner() {
        return owner;
    }

    public Long getId() {
        return id;
    }

    /** The school this account belongs to; the owner belongs to the platform row. */
    public Long getSchoolId() {
        return schoolId;
    }

    public String getFullName() {
        return fullName;
    }

    public boolean hasRole(String role) {
        String authority = role.startsWith("ROLE_") ? role : "ROLE_" + role;
        return authorities.stream().anyMatch(a -> a.getAuthority().equals(authority));
    }

    /** True for Student/Parent accounts that only use the portal. */
    public boolean isPortalUser() {
        return (hasRole("STUDENT") || hasRole("PARENT")) && authorities.size() == 1;
    }

    /** Comma separated role names without prefix, for display. */
    public String getRoleNames() {
        if (isVisiting()) {
            return "Owner";
        }
        return String.join(", ", authorities.stream()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .map(r -> r.charAt(0) + r.substring(1).toLowerCase())
                .toList());
    }

    public String getInitials() {
        String[] parts = fullName == null ? new String[0] : fullName.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length && sb.length() < 2; i++) {
            if (!parts[i].isEmpty()) {
                sb.append(Character.toUpperCase(parts[i].charAt(0)));
            }
        }
        return sb.toString();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
