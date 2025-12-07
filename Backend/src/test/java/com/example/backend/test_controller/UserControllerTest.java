package com.example.backend.test_controller;

import com.example.backend.controller.UserController;
import com.example.backend.model.house.House;
import com.example.backend.model.task.Task;
import com.example.backend.model.user.Role;
import com.example.backend.model.user.User;
import com.example.backend.model.user.UserLoginRequest;
import com.example.backend.model.user.UserSignupRequest;
import com.example.backend.model.user.UserUpdateRequest;
import com.example.backend.model.user_permission.UserPermission;
import com.example.backend.repository.HouseRepository;
import com.example.backend.repository.UserPermissionsRepository;
import com.example.backend.repository.UserRepository;
import com.example.backend.service.UserRoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private HouseRepository houseRepository;

    @Mock
    private UserRoleService userRoleService;

    @Mock
    private UserPermissionsRepository userPermissionsRepository;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // --------------------------------------------------------
    // createUser()
    // --------------------------------------------------------

    @Test
    void createUser_success_firstUserIsOwner() {
        UserSignupRequest request = new UserSignupRequest();
        request.setEmail("a@a.com");
        request.setName("A");
        request.setPasswordHash("pw");
        request.setHouseId(1L);

        House house = new House();
        house.setUsers(new ArrayList<>());

        when(userRepository.findByEmail("a@a.com")).thenReturn(Optional.empty());
        when(houseRepository.findById(1L)).thenReturn(Optional.of(house));

        boolean result = userController.createUser(request);

        assertTrue(result);
        verify(userPermissionsRepository).save(any(UserPermission.class));
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_fails_userAlreadyExists() {
        UserSignupRequest req = new UserSignupRequest();
        req.setEmail("x@x.com");

        when(userRepository.findByEmail("x@x.com")).thenReturn(Optional.of(new User()));

        assertThrows(RuntimeException.class, () -> userController.createUser(req));
    }

    @Test
    void createUser_fails_missingFields() {
        UserSignupRequest req = new UserSignupRequest();
        req.setEmail(null);
        req.setName("A");
        req.setPasswordHash("pw");

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> userController.createUser(req));
    }

    @Test
    void createUser_houseNotFound() {
        UserSignupRequest req = new UserSignupRequest();
        req.setEmail("a");
        req.setName("b");
        req.setPasswordHash("c");
        req.setHouseId(99L);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(houseRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> userController.createUser(req));
    }

    // --------------------------------------------------------
    // loginUser()
    // --------------------------------------------------------

    @Test
    void loginUser_success() {
        UserLoginRequest req = new UserLoginRequest();
        req.setEmail("a");
        req.setPasswordHash("pw");

        User user = new User();

        when(userRepository.findByEmailAndPasswordHash("a", "pw"))
                .thenReturn(Optional.of(user));

        assertEquals(user, userController.loginUser(req));
    }

    @Test
    void loginUser_fails_invalidCredentials() {
        UserLoginRequest req = new UserLoginRequest();
        req.setEmail("a");
        req.setPasswordHash("pw");

        when(userRepository.findByEmailAndPasswordHash(anyString(), anyString()))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> userController.loginUser(req));
    }

    // --------------------------------------------------------
    // updateUser()
    // --------------------------------------------------------

    @Test
    void updateUser_success_allFields() {
        User user = new User();
        user.setEmail("old");

        UserUpdateRequest update = new UserUpdateRequest();
        update.setEmail("new");
        update.setName("newname");
        update.setPasswordHash("newpw");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("new")).thenReturn(Optional.empty());
        when(userRepository.save(user)).thenReturn(user);

        User updated = userController.updateUser(1L, update);

        assertEquals("new", updated.getEmail());
        assertEquals("newname", updated.getName());
        assertEquals("newpw", updated.getPasswordHash());
    }

    @Test
    void updateUser_fails_userNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        UserUpdateRequest req = new UserUpdateRequest();

        assertThrows(RuntimeException.class,
                () -> userController.updateUser(1L, req));
    }

    @Test
    void updateUser_fails_emailExists() {
        User user = new User();

        UserUpdateRequest req = new UserUpdateRequest();
        req.setEmail("exists@example.com");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("exists@example.com"))
                .thenReturn(Optional.of(new User()));

        assertThrows(RuntimeException.class,
                () -> userController.updateUser(1L, req));
    }

    // --------------------------------------------------------
    // deleteUser()
    // --------------------------------------------------------

    @Test
    void deleteUser_success_ownerAloneInHouse() {
        House house = new House();
        User owner = new User();
        owner.setRole(Role.OWNER);
        owner.setHouse(house);

        house.setUsers(List.of(owner));

        when(userRepository.existsById(1L)).thenReturn(true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));

        String result = userController.deleteUser(1L);

        assertEquals("User deleted successfully", result);
        verify(userRepository).deleteById(1L);
    }

    @Test
    void deleteUser_fails_ownerWithOthers() {
        House house = new House();
        User owner = new User();
        owner.setRole(Role.OWNER);
        owner.setHouse(house);

        User other = new User();
        house.setUsers(Arrays.asList(owner, other));

        when(userRepository.existsById(1L)).thenReturn(true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(owner));

        assertThrows(RuntimeException.class, () -> userController.deleteUser(1L));
    }

    @Test
    void deleteUser_notOwner_deletesFine() {
        House house = new House();
        User user = new User();
        user.setRole(Role.MEMBER);
        user.setHouse(house);
        house.setUsers(List.of(user));

        when(userRepository.existsById(1L)).thenReturn(true);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        String msg = userController.deleteUser(1L);

        assertEquals("User deleted successfully", msg);
        verify(userRepository).deleteById(1L);
    }

    @Test
    void deleteUser_fails_userNotFound() {
        when(userRepository.existsById(5L)).thenReturn(false);

        assertThrows(RuntimeException.class,
                () -> userController.deleteUser(5L));
    }

    // --------------------------------------------------------
    // getUserById()
    // --------------------------------------------------------

    @Test
    void getUserById_success() {
        User user = new User();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertEquals(user, userController.getUserById(1L));
    }

    @Test
    void getUserById_notFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> userController.getUserById(1L));
    }

    // --------------------------------------------------------
    // getUserTasks()
    // --------------------------------------------------------

    @Test
    void getUserTasks_success() {
        User user = new User();
        Task t = new Task();
        user.setTasks(List.of(t));

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        List<Task> result = userController.getUserTasks(1L);

        assertEquals(1, result.size());
    }

    @Test
    void getUserTasks_notFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> userController.getUserTasks(1L));
    }

    // --------------------------------------------------------
    // getAllUsers()
    // --------------------------------------------------------

    @Test
    void getAllUsers_success() {
        List<User> list = List.of(new User());
        when(userRepository.findAll()).thenReturn(list);

        assertEquals(list, userController.getAllUsers());
    }

    // --------------------------------------------------------
    // adminUpdateUserPermissions()
    // --------------------------------------------------------

    @Test
    void adminUpdateUserPermissions_success() {
        UserPermission up = new UserPermission();

        ResponseEntity<String> res =
                userController.adminUpdateUserPermissions(1L, 2L, up);

        assertEquals("User permissions updated successfully!", res.getBody());
        verify(userRoleService).ownerChangeUserPermissions(1L, 2L, up);
    }
}
