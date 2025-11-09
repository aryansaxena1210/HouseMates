package com.example.backend.service;

import com.example.backend.model.user.ChannelRole;
import com.example.backend.model.user.User;
import com.example.backend.model.user.UserRole;
import com.example.backend.model.user_permission.UserPermission;
import com.example.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserRoleService {

    private final UserRepository userRepository;

    public UserRoleService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Map permissions to role
    public void updateRoleFromPermissions(User user) {
        UserPermission p = user.getPermissions();
        if (p.isAccessPayments() && p.isAccessGpas() && p.isAccessEvents() && p.isAccessTasks()) {
            user.setRole(UserRole.PRESIDENT);
        } else if (p.isAccessPayments() || p.isAccessGpas() || p.isAccessEvents() || p.isAccessTasks()) {
            user.setRole(UserRole.MANAGER);
        } else {
            user.setRole(UserRole.MEMBER);
        }
    }

    public void ownerChangeUserPermissions(Long ownerId, Long userId, UserPermission newPermissions) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new RuntimeException("Owner not found"));
        User userToChange = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        if (owner.getRole() != UserRole.PRESIDENT) {
            throw new IllegalStateException("Only OWNER can change admin permissions");
        }

        userToChange.setPermissions(newPermissions);
        updateRoleFromPermissions(userToChange);
        userRepository.save(userToChange);
    }
}
