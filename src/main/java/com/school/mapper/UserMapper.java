package com.school.mapper;

import com.school.dto.UserForm;
import com.school.entity.Role;
import com.school.entity.User;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class UserMapper {

    public UserForm toForm(User u) {
        UserForm f = new UserForm();
        f.setId(u.getId());
        f.setUsername(u.getUsername());
        f.setFullName(u.getFullName());
        f.setEmail(u.getEmail());
        f.setPhone(u.getPhone());
        f.setEnabled(u.isEnabled());
        f.setRoles(u.getRoles().stream().map(Role::getName).collect(Collectors.toSet()));
        return f;
    }
}
