package com.example.backend.test_service;

import com.example.backend.model.house.House;
import com.example.backend.model.user.Role;
import com.example.backend.model.user.User;
import com.example.backend.model.user_permission.UserPermission;
import com.example.backend.repository.HouseRepository;
import com.example.backend.repository.UserPermissionsRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.UserRoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserRoleServiceSystemTest {

    @Autowired
    private UserRoleService userRoleService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HouseRepository houseRepository;

    @Autowired
    private UserPermissionsRepository userPermissionsRepository;

    private House testHouse;

    @BeforeEach
    void setUp() {
        // Clean up database
        userRepository.deleteAll();
        userPermissionsRepository.deleteAll();
        houseRepository.deleteAll();

        // Create test house
        testHouse = new House();
        testHouse.setName("Test House");
        testHouse.setAddress("123 Test St");
        testHouse.setGreek(false);
        testHouse = houseRepository.save(testHouse);
    }

    // updateRoleFromPermissions() — role mapping tests

    @Test
    void testRoleBecomesOwner_allPermissionsTrue() {
        // Given
        User user = new User();
        user.setName("Test User");
        user.setEmail("test@test.com");
        user.setPasswordHash("hash");
        user.setHouse(testHouse);

        UserPermission permissions = new UserPermission();
        permissions.setAccessPayments(true);
        permissions.setAccessGpas(true);
        permissions.setAccessEvents(true);
        permissions.setAccessTasks(true);
        permissions = userPermissionsRepository.save(permissions);

        user.setPermissions(permissions);
        user = userRepository.save(user);

        // When
        userRoleService.updateRoleFromPermissions(user);

        // Then
        assertEquals(Role.OWNER, user.getRole());

        // Verify in database
        User savedUser = userRepository.findById(user.getId()).orElseThrow();
    }


    @Test
    void testRoleBecomesMember_allPermissionsFalse() {
        // Given - all permissions false
        User user = new User();
        user.setName("Member User");
        user.setEmail("member@test.com");
        user.setPasswordHash("hash");
        user.setHouse(testHouse);

        UserPermission permissions = new UserPermission();
        permissions.setAccessPayments(false);
        permissions.setAccessGpas(false);
        permissions.setAccessEvents(false);
        permissions.setAccessTasks(false);
        permissions = userPermissionsRepository.save(permissions);

        user.setPermissions(permissions);
        user = userRepository.save(user);

        // When
        userRoleService.updateRoleFromPermissions(user);

        // Then
        assertEquals(Role.MEMBER, user.getRole());

        // Verify in database
        User savedUser = userRepository.findById(user.getId()).orElseThrow();
        assertEquals(Role.MEMBER, savedUser.getRole());
    }

    @Test
    void testRoleBecomesAdmin_onlyOnePermissionTrue() {
        // Given - only one permission true
        User user = new User();
        user.setName("Admin User");
        user.setEmail("admin@test.com");
        user.setPasswordHash("hash");
        user.setHouse(testHouse);

        UserPermission permissions = new UserPermission();
        permissions.setAccessPayments(false);
        permissions.setAccessGpas(true); // Only this one
        permissions.setAccessEvents(false);
        permissions.setAccessTasks(false);
        permissions = userPermissionsRepository.save(permissions);

        user.setPermissions(permissions);
        user = userRepository.save(user);

        // When
        userRoleService.updateRoleFromPermissions(user);

        // Then
        assertEquals(Role.ADMIN, user.getRole());
    }

    @Test
    void testOwnerNotFound_throwsException() {
        // Given - target user exists
        User target = new User();
        target.setName("Target User");
        target.setEmail("target@test.com");
        target.setPasswordHash("hash");
        target.setHouse(testHouse);
        UserPermission targetPerms = userPermissionsRepository.save(new UserPermission());
        target.setPermissions(targetPerms);
        target = userRepository.save(target);

        // When & Then - owner doesn't exist
        User finalTarget = target;
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userRoleService.ownerChangeUserPermissions(99999L, finalTarget.getId(), new UserPermission())
        );

        assertTrue(ex.getMessage().contains("Owner not found") ||
                ex.getMessage().contains("not found"));
    }

    @Test
    void testUserToChangeNotFound_throwsException() {
        // Given - owner exists
        User owner = new User();
        owner.setName("Owner User");
        owner.setEmail("owner@test.com");
        owner.setPasswordHash("hash");
        owner.setRole(Role.OWNER);
        owner.setHouse(testHouse);
        UserPermission ownerPerms = userPermissionsRepository.save(new UserPermission(true, true, true, true));
        owner.setPermissions(ownerPerms);
        owner = userRepository.save(owner);

        // When & Then - target user doesn't exist
        User finalOwner = owner;
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> userRoleService.ownerChangeUserPermissions(finalOwner.getId(), 99999L, new UserPermission())
        );

        assertTrue(ex.getMessage().contains("User not found") ||
                ex.getMessage().contains("not found"));
    }

    @Test
    void testMemberCannotChangePermissions() {
        // Given - create member
        User member = new User();
        member.setName("Member User");
        member.setEmail("member@test.com");
        member.setPasswordHash("hash");
        member.setRole(Role.MEMBER);
        member.setHouse(testHouse);
        UserPermission memberPerms = userPermissionsRepository.save(new UserPermission());
        member.setPermissions(memberPerms);
        member = userRepository.save(member);

        // Create target user
        User target = new User();
        target.setName("Target User");
        target.setEmail("target@test.com");
        target.setPasswordHash("hash");
        target.setRole(Role.MEMBER);
        target.setHouse(testHouse);
        UserPermission targetPerms = userPermissionsRepository.save(new UserPermission());
        target.setPermissions(targetPerms);
        target = userRepository.save(target);

        // When & Then - member tries to change permissions (should fail)
        User finalMember = member;
        User finalTarget = target;
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> userRoleService.ownerChangeUserPermissions(finalMember.getId(), finalTarget.getId(), new UserPermission())
        );
    }


}