package com.example.backend;

import com.example.backend.controller.HouseController;
import com.example.backend.controller.UserController;
import com.example.backend.model.house.House;
import com.example.backend.model.house.HouseCreateRequest;
import com.example.backend.model.user.Role;
import com.example.backend.model.user.User;
import com.example.backend.model.user_permission.UserPermission;
import com.example.backend.repository.HouseRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.UserRoleService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AryanSystemTest {

    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private UserRoleService userRoleService;

    @Test
    void sampleTest() {
        assertEquals(4, 2 + 2);
    }


    @Test
    void managerCannotChangeUserPermissions() {
        // Arrange
        Long managerId = 10L;
        Long targetUserId = 20L;

        User manager = new User();
        manager.setId(managerId);
        manager.setRole(Role.ADMIN);  // <-- NOT OWNER

        User targetUser = new User();
        targetUser.setId(targetUserId);
        targetUser.setRole(Role.MEMBER);

        // Mock repo results
        when(userRepository.findById(managerId)).thenReturn(Optional.of(manager));
        when(userRepository.findById(targetUserId)).thenReturn(Optional.of(targetUser));

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> {
            userRoleService.ownerChangeUserPermissions(
                    managerId,
                    targetUserId,
                    new UserPermission(true, true, false, false)
            );
        });

        // Verify that the repository NEVER saved anything
        verify(userRepository, never()).save(any());
    }




    @Mock
    private HouseRepository houseRepository;

    @InjectMocks
    private HouseController houseController;  // or controller if logic is inside controller

    @Test
    void updateHouse_failsWhenAddressAlreadyExists() {
        // Arrange
        Long houseId = 1L;

        House existingHouse = new House();
        existingHouse.setId(houseId);
        existingHouse.setAddress("123 A St");

        // The update request tries to change address
        HouseCreateRequest request = new HouseCreateRequest();
        request.setAddress("456 B St");

        // Simulate: house with ID exists
        when(houseRepository.findById(houseId))
                .thenReturn(Optional.of(existingHouse));

        // Simulate: another house already has the “456 B St” address
        House anotherHouse = new House();
        anotherHouse.setId(2L);
        anotherHouse.setAddress("456 B St");

        when(houseRepository.findByAddress("456 B St"))
                .thenReturn(Optional.of(anotherHouse));

        // Act + Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                houseController.updateHouse(houseId, request)
        );

        assertTrue(ex.getMessage().contains("another house with same address"));

        // Verify that update/save NEVER occurs
        verify(houseRepository, never()).save(any());
    }


    @InjectMocks
    private UserController userController;

    @Test
    void createHouse_failsWhenAddressAlreadyExists() {
        // Arrange
        HouseCreateRequest request = new HouseCreateRequest();
        request.setAddress("123 A St");
        request.setName("Alpha House");
        request.setGreek(true);

        // Simulate existing house with same address
        House existing = new House();
        existing.setId(10L);
        existing.setAddress("123 A St");

        when(houseRepository.findByAddress("123 A St"))
                .thenReturn(Optional.of(existing));

        // Act + Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                houseController.createHouse(request)
        );

        assertTrue(ex.getMessage().contains("same address"));

        // And: ensure save() was NEVER called
        verify(houseRepository, never()).save(any());
    }


    @Test
    void deleteUser_ownerIsOnlyUser_deletesSuccessfully() {
        Long ownerId = 1L;

        // Mock owner
        User owner = new User();
        owner.setId(ownerId);
        owner.setRole(Role.OWNER);

        // Mock house with only this owner
        House house = new House();
        house.setUsers(List.of(owner)); // only one user
        owner.setHouse(house);

        // Mock repository behavior
        when(userRepository.existsById(ownerId)).thenReturn(true);
        when(userRepository.findById(ownerId)).thenReturn(Optional.of(owner));

        // Act
        String result = userController.deleteUser(ownerId);

        // Assert
        assertEquals("User deleted successfully", result);

        // Ensure delete was called
        verify(userRepository).deleteById(ownerId);
    }


    @Test
    void deleteUser_ownerHasOtherUsers_throwsException() {
        Long ownerId = 1L;

        // Mock owner
        User owner = new User();
        owner.setId(ownerId);
        owner.setRole(Role.OWNER);

        // Mock another user
        User otherUser = new User();
        otherUser.setId(2L);
        otherUser.setRole(Role.MEMBER);

        // Mock house with 2 users
        House house = new House();
        house.setUsers(List.of(owner, otherUser));
        owner.setHouse(house);

        // Mock repository behavior
        when(userRepository.existsById(ownerId)).thenReturn(true);
        when(userRepository.findById(ownerId)).thenReturn(Optional.of(owner));

        // Act + Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                userController.deleteUser(ownerId)
        );

        assertTrue(ex.getMessage().contains("Owner cannot exit the house"));

        // Ensure delete was NOT called
        verify(userRepository, never()).deleteById(any());
    }

}
