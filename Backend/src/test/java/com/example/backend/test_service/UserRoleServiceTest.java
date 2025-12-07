package com.example.backend.test_service;

import com.example.backend.model.user.Role;
import com.example.backend.model.user.User;
import com.example.backend.model.user_permission.UserPermission;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.UserRoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRoleServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserRoleService userRoleService;

    private User user;
    private UserPermission permissions;

    @BeforeEach
    void setup() {
        user = new User();
        permissions = new UserPermission();
        user.setPermissions(permissions);
    }

    // --------------------------------------------------------
    // updateRoleFromPermissions() — role mapping tests
    // --------------------------------------------------------

    @Test
    void testRoleBecomesOwner() {
        permissions.setAccessPayments(true);
        permissions.setAccessGpas(true);
        permissions.setAccessEvents(true);
        permissions.setAccessTasks(true);

        userRoleService.updateRoleFromPermissions(user);

        assertEquals(Role.OWNER, user.getRole());
    }

    @Test
    void testRoleBecomesAdmin() {
        permissions.setAccessPayments(true); // at least one true

        userRoleService.updateRoleFromPermissions(user);

        assertEquals(Role.ADMIN, user.getRole());
    }

    @Test
    void testRoleBecomesMember() {
        // all permissions false by default
        userRoleService.updateRoleFromPermissions(user);

        assertEquals(Role.MEMBER, user.getRole());
    }

    // --------------------------------------------------------
    // ownerChangeUserPermissions()
    // --------------------------------------------------------

    @Test
    void testOwnerChangesPermissionsSuccessfully() {
        // OWNER
        User owner = new User();
        owner.setId(1L);
        owner.setRole(Role.OWNER);

        // User to change
        User target = new User();
        target.setId(2L);
        target.setPermissions(new UserPermission());

        UserPermission newPerms = new UserPermission();
        newPerms.setAccessPayments(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(userRepository.findById(2L)).thenReturn(Optional.of(target));
        when(userRepository.save(any(User.class))).thenReturn(target);

        userRoleService.ownerChangeUserPermissions(1L, 2L, newPerms);

        assertTrue(target.getPermissions().isAccessPayments());
        assertEquals(Role.ADMIN, target.getRole()); // based on new permissions
        verify(userRepository).save(target);
    }

    @Test
    void testOwnerNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> userRoleService.ownerChangeUserPermissions(1L, 2L, new UserPermission()));
    }

    @Test
    void testUserToChangeNotFound() {
        User owner = new User();
        owner.setId(1L);
        owner.setRole(Role.OWNER);

        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> userRoleService.ownerChangeUserPermissions(1L, 2L, new UserPermission()));
    }

    @Test
    void testNonOwnerCannotChangePermissions() {
        // not an OWNER
        User nonOwner = new User();
        nonOwner.setId(1L);
        nonOwner.setRole(Role.ADMIN);

        User target = new User();
        target.setId(2L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(nonOwner));
        when(userRepository.findById(2L)).thenReturn(Optional.of(target));

        assertThrows(IllegalStateException.class,
                () -> userRoleService.ownerChangeUserPermissions(1L, 2L, new UserPermission()));
    }
}
