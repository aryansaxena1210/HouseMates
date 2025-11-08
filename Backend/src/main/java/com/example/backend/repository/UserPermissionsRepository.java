package com.example.backend.repository;

import com.example.backend.model.user_permission.UserPermission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserPermissionsRepository extends JpaRepository<UserPermission, Long> {
}
