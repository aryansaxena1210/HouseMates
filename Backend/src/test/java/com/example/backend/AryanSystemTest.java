package com.example.backend;

import com.example.backend.controller.HouseController;
import com.example.backend.controller.UserController;
import com.example.backend.model.house.House;
import com.example.backend.model.house.HouseCreateRequest;
import com.example.backend.model.user.Role;
import com.example.backend.model.user.User;
import com.example.backend.model.user_permission.UserPermission;
import com.example.backend.repository.HouseRepository;
import com.example.backend.repository.UserPermissionsRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.UserRoleService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ActiveProfiles("test")
@SpringBootTest
@Transactional
public class AryanSystemTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HouseRepository houseRepository;

    @Autowired
    private UserPermissionsRepository userPermissionsRepository;

    @Autowired
    private UserController userController;

    @Autowired
    private HouseController houseController;

    @Autowired
    private UserRoleService userRoleService;

    @BeforeEach
    void setUp() {
        // Clean up database in proper order
        userRepository.deleteAll();
        userPermissionsRepository.deleteAll();
        houseRepository.deleteAll();
    }

    // -------------------------------------------------------------------------
    // SAMPLE SIMPLE TEST
    // -------------------------------------------------------------------------
    @Test
    void contextLoads() {
        assertNotNull(userRepository);
        assertNotNull(houseRepository);
        assertNotNull(userController);
        assertNotNull(houseController);
    }

    // -------------------------------------------------------------------------
    // 1. managerCannotChangeUserPermissions
    // -------------------------------------------------------------------------
    @Test
    void managerCannotChangeUserPermissions() {
        // Create house first
        House house = new House();
        house.setName("Test House");
        house.setAddress("123 Test St");
        house.setGreek(false);
        house = houseRepository.save(house);

        // Create manager (ADMIN role)
        User manager = new User();
        manager.setName("Manager User");
        manager.setEmail("manager@test.com");
        manager.setPasswordHash("hash");
        manager.setRole(Role.ADMIN);
        manager.setHouse(house);
        UserPermission managerPerm = new UserPermission(true, true, true, true);
        managerPerm = userPermissionsRepository.save(managerPerm);
        manager.setPermissions(managerPerm);
        manager = userRepository.save(manager);

        // Create target user (MEMBER role)
        User target = new User();
        target.setName("Target User");
        target.setEmail("target@test.com");
        target.setPasswordHash("hash");
        target.setRole(Role.MEMBER);
        target.setHouse(house);
        UserPermission targetPerm = new UserPermission();
        targetPerm = userPermissionsRepository.save(targetPerm);
        target.setPermissions(targetPerm);
        target = userRepository.save(target);

        User finalManager = manager;
        User finalTarget = target;

        // Only OWNER can change permissions, ADMIN cannot
        assertThrows(IllegalStateException.class, () ->
                userRoleService.ownerChangeUserPermissions(
                        finalManager.getId(),
                        finalTarget.getId(),
                        new UserPermission(true, true, false, false)
                )
        );
    }

    // -------------------------------------------------------------------------
    // 2. updateHouse_failsWhenAddressAlreadyExists
    // -------------------------------------------------------------------------
    @Test
    void updateHouse_failsWhenAddressAlreadyExists() {
        // Create first house
        House h1 = new House();
        h1.setAddress("123 A St");
        h1.setName("H1");
        h1.setGreek(false);
        h1 = houseRepository.save(h1);

        // Create second house with different address
        House h2 = new House();
        h2.setAddress("456 B St");
        h2.setName("H2");
        h2.setGreek(false);
        h2 = houseRepository.save(h2);

        // Try to update h1's address to h2's address
        HouseCreateRequest request = new HouseCreateRequest();
        request.setAddress("456 B St");

        House finalH1 = h1;
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                houseController.updateHouse(finalH1.getId(), request)
        );

        assertTrue(ex.getMessage().contains("same address") ||
                        ex.getMessage().contains("another house"),
                "Exception message should mention duplicate address");
    }

    // -------------------------------------------------------------------------
    // 3. createHouse_failsWhenAddressAlreadyExists
    // -------------------------------------------------------------------------
    @Test
    void createHouse_failsWhenAddressAlreadyExists() {
        // Create existing house
        House existing = new House();
        existing.setAddress("123 A St");
        existing.setName("Existing");
        existing.setGreek(false);
        houseRepository.save(existing);

        // Try to create new house with same address
        HouseCreateRequest request = new HouseCreateRequest();
        request.setAddress("123 A St");
        request.setName("Alpha House");
        request.setGreek(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                houseController.createHouse(request)
        );

        assertTrue(ex.getMessage().contains("same address"),
                "Exception message should mention duplicate address");
    }

    // -------------------------------------------------------------------------
    // 4. deleteUser_ownerIsOnlyUser_deletesSuccessfully
    // -------------------------------------------------------------------------
    @Test
    void deleteUser_ownerIsOnlyUser_deletesSuccessfully() {
        // Create house
        House house = new House();
        house.setName("House1");
        house.setAddress("Addr1");
        house.setGreek(false);
        house = houseRepository.save(house);

        // Create owner as the only user
        User owner = new User();
        owner.setName("Owner User");
        owner.setEmail("owner@test.com");
        owner.setPasswordHash("hash");
        owner.setRole(Role.OWNER);
        owner.setHouse(house);
        UserPermission ownerPerm = new UserPermission(true, true, true, true);
        ownerPerm = userPermissionsRepository.save(ownerPerm);
        owner.setPermissions(ownerPerm);
        owner = userRepository.save(owner);

        // Delete the owner (should succeed since they're alone)
        String result = userController.deleteUser(owner.getId());

        assertEquals("User deleted successfully", result);
        assertFalse(userRepository.existsById(owner.getId()),
                "Owner should be deleted from database");
    }

    // -------------------------------------------------------------------------
    // Test 5 - owner should be able to change user permissions
    // -------------------------------------------------------------------------
    @Test
    void ownerCanChangeUserPermissions() {
        // Create house
        House house = new House();
        house.setName("Test House");
        house.setAddress("123 Permission St");
        house.setGreek(false);
        house = houseRepository.save(house);

        // Create owner
        User owner = new User();
        owner.setName("Owner User");
        owner.setEmail("owner@test.com");
        owner.setPasswordHash("hash");
        owner.setRole(Role.OWNER);
        owner.setHouse(house);
        UserPermission ownerPerm = new UserPermission(true, true, true, true);
        ownerPerm = userPermissionsRepository.save(ownerPerm);
        owner.setPermissions(ownerPerm);
        owner = userRepository.save(owner);

        // Create member
        User member = new User();
        member.setName("Member User");
        member.setEmail("member@test.com");
        member.setPasswordHash("hash");
        member.setRole(Role.MEMBER);
        member.setHouse(house);
        UserPermission memberPerm = new UserPermission();
        memberPerm = userPermissionsRepository.save(memberPerm);
        member.setPermissions(memberPerm);
        member = userRepository.save(member);

        // Owner should be able to change member permissions
        UserPermission newPermissions = new UserPermission(true, false, true, false);

        User finalOwner = owner;
        User finalMember = member;
        assertDoesNotThrow(() ->
                userRoleService.ownerChangeUserPermissions(
                        finalOwner.getId(),
                        finalMember.getId(),
                        newPermissions
                )
        );
    }

    // -------------------------------------------------------------------------
    // ADDITIONAL TEST: Member cannot be deleted if they don't exist
    // -------------------------------------------------------------------------
    @Test
    void deleteUser_nonExistentUser_throwsException() {
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                userController.deleteUser(99999L)
        );

        assertTrue(ex.getMessage().contains("not found") ||
                        ex.getMessage().contains("Userzzzz not found"),
                "Exception should indicate user was not found");
    }
}