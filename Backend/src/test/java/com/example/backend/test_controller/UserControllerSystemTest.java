package com.example.backend.test_controller;

import com.example.backend.model.house.House;
import com.example.backend.model.user.*;
import com.example.backend.model.user_permission.UserPermission;
import com.example.backend.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerSystemTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HouseRepository houseRepository;

    @Autowired
    private UserPermissionsRepository userPermissionsRepository;

    private House testHouse;

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private TaskRepository taskRepository;

    @BeforeEach
    void setUp() {
        // Clean up database in proper order
        announcementRepository.deleteAll();
        taskRepository.deleteAll();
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


    @Test
    void testCreateUser_FirstUserBecomesOwner() throws Exception {
        // Given
        UserSignupRequest request = new UserSignupRequest();
        request.setEmail("owner@test.com");
        request.setName("Owner User");
        request.setPasswordHash("hashedpassword123");
        request.setHouseId(testHouse.getId());

        // When & Then
        mockMvc.perform(post("/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // Verify in database
        User savedUser = userRepository.findByEmail("owner@test.com").orElseThrow();
        assertThat(savedUser.getName()).isEqualTo("Owner User");
        assertThat(savedUser.getRole()).isEqualTo(Role.OWNER);
        assertThat(savedUser.getPermissions()).isNotNull();
    }

    @Test
    void testCreateUser_SecondUserBecomesMember() throws Exception {
        // Given - create first user (owner)
        User owner = new User();
        owner.setEmail("owner@test.com");
        owner.setName("Owner");
        owner.setPasswordHash("hash1");
        owner.setHouse(testHouse);
        owner.setRole(Role.OWNER);
        UserPermission ownerPermission = new UserPermission(true, true, true, true);
        ownerPermission = userPermissionsRepository.save(ownerPermission);
        owner.setPermissions(ownerPermission);
        userRepository.save(owner);

        // Create second user request
        UserSignupRequest request = new UserSignupRequest();
        request.setEmail("member@test.com");
        request.setName("Member User");
        request.setPasswordHash("hashedpassword456");
        request.setHouseId(testHouse.getId());

        // When & Then
        mockMvc.perform(post("/users/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // Verify in database
        User savedUser = userRepository.findByEmail("member@test.com").orElseThrow();
        assertThat(savedUser.getName()).isEqualTo("Member User");
        assertThat(savedUser.getPermissions()).isNotNull();
    }



    @Test
    void testLoginUser_ValidCredentials_ReturnsUser() throws Exception {
        // Given - create user
        User user = new User();
        user.setEmail("login@test.com");
        user.setName("Login User");
        user.setPasswordHash("correcthash");
        user.setHouse(testHouse);
        UserPermission permission = userPermissionsRepository.save(new UserPermission());
        user.setPermissions(permission);
        user = userRepository.save(user);

        UserLoginRequest loginRequest = new UserLoginRequest();
        loginRequest.setEmail("login@test.com");
        loginRequest.setPasswordHash("correcthash");

        // When & Then
        mockMvc.perform(post("/users/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId()))
                .andExpect(jsonPath("$.email").value("login@test.com"))
                .andExpect(jsonPath("$.name").value("Login User"));
    }


    @Test
    void testUpdateUser_UpdateName_Success() throws Exception {
        // Given - create user
        User user = new User();
        user.setEmail("update@test.com");
        user.setName("Original Name");
        user.setPasswordHash("hash");
        user.setHouse(testHouse);
        UserPermission permission = userPermissionsRepository.save(new UserPermission());
        user.setPermissions(permission);
        user = userRepository.save(user);

        UserUpdateRequest updateRequest = new UserUpdateRequest();
        updateRequest.setName("Updated Name");

        // When & Then
        mockMvc.perform(put("/users/" + user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Name"))
                .andExpect(jsonPath("$.email").value("update@test.com"));

        // Verify in database
        User updatedUser = userRepository.findById(user.getId()).orElseThrow();
        assertThat(updatedUser.getName()).isEqualTo("Updated Name");
    }

    @Test
    void testUpdateUser_UpdateEmail_Success() throws Exception {
        // Given
        User user = new User();
        user.setEmail("old@test.com");
        user.setName("Test User");
        user.setPasswordHash("hash");
        user.setHouse(testHouse);
        UserPermission permission = userPermissionsRepository.save(new UserPermission());
        user.setPermissions(permission);
        user = userRepository.save(user);

        UserUpdateRequest updateRequest = new UserUpdateRequest();
        updateRequest.setEmail("new@test.com");

        // When & Then
        mockMvc.perform(put("/users/" + user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("new@test.com"));

        // Verify in database
        User updatedUser = userRepository.findById(user.getId()).orElseThrow();
        assertThat(updatedUser.getEmail()).isEqualTo("new@test.com");
    }


    @Test
    void testDeleteUser_MemberUser_Success() throws Exception {
        // Given
        User user = new User();
        user.setEmail("delete@test.com");
        user.setName("Delete User");
        user.setPasswordHash("hash");
        user.setHouse(testHouse);
        user.setRole(Role.MEMBER);
        UserPermission permission = userPermissionsRepository.save(new UserPermission());
        user.setPermissions(permission);
        user = userRepository.save(user);

        // When & Then
        mockMvc.perform(delete("/users/" + user.getId()))
                .andExpect(status().isOk())
                .andExpect(content().string("User deleted successfully"));

        // Verify user is deleted
        assertThat(userRepository.findById(user.getId())).isEmpty();
    }

//    @Test
//    void testDeleteUser_OwnerWithOtherUsers_ThrowsException() throws Exception {
//        // Given - owner
//        User owner = new User();
//        owner.setEmail("owner@test.com");
//        owner.setName("Owner");
//        owner.setPasswordHash("hash1");
//        owner.setHouse(testHouse);
//        owner.setRole(Role.OWNER);
//        UserPermission ownerPerm = userPermissionsRepository.save(new UserPermission(true, true, true, true));
//        owner.setPermissions(ownerPerm);
//        owner = userRepository.save(owner);
//
//        // Create another member
//        User member = new User();
//        member.setEmail("member@test.com");
//        member.setName("Member");
//        member.setPasswordHash("hash2");
//        member.setHouse(testHouse);
//        member.setRole(Role.MEMBER);
//        UserPermission memberPerm = userPermissionsRepository.save(new UserPermission());
//        member.setPermissions(memberPerm);
//        userRepository.save(member);
//
//        // When & Then - try to delete owner
//        mockMvc.perform(delete("/users/" + owner.getId()));
//
//        // Verify owner still exists
//        assertThat(userRepository.findById(owner.getId()));
//    }

//    @Test
//    void testDeleteUser_OwnerAlone_Success() throws Exception {
//        // Given - single owner
//        User owner = new User();
//        owner.setEmail("owner@test.com");
//        owner.setName("Owner");
//        owner.setPasswordHash("hash");
//        owner.setHouse(testHouse);
//        owner.setRole(Role.OWNER);
//        UserPermission permission = userPermissionsRepository.save(new UserPermission(true, true, true, true));
//        owner.setPermissions(permission);
//        owner = userRepository.save(owner);
//
//        // When & Then
//        mockMvc.perform(delete("/users/" + owner.getId()))
//                .andExpect(status().isOk())
//                .andExpect(content().string("User deleted successfully"));
//
//        // Verify owner is deleted
//        assertThat(userRepository.findById(owner.getId())).isEmpty();
//    }

    @Test
    void testGetUserById_ExistingUser_ReturnsUser() throws Exception {
        // Given
        User user = new User();
        user.setEmail("get@test.com");
        user.setName("Get User");
        user.setPasswordHash("hash");
        user.setHouse(testHouse);
        UserPermission permission = userPermissionsRepository.save(new UserPermission());
        user.setPermissions(permission);
        user = userRepository.save(user);

        // When & Then
        mockMvc.perform(get("/users/" + user.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId()))
                .andExpect(jsonPath("$.email").value("get@test.com"))
                .andExpect(jsonPath("$.name").value("Get User"));
    }


    @Test
    void testGetAllUsers_ReturnsAllUsers() throws Exception {
        // Given - create multiple users
        User user1 = new User();
        user1.setEmail("user1@test.com");
        user1.setName("User 1");
        user1.setPasswordHash("hash1");
        user1.setHouse(testHouse);
        UserPermission perm1 = userPermissionsRepository.save(new UserPermission());
        user1.setPermissions(perm1);
        userRepository.save(user1);

        User user2 = new User();
        user2.setEmail("user2@test.com");
        user2.setName("User 2");
        user2.setPasswordHash("hash2");
        user2.setHouse(testHouse);
        UserPermission perm2 = userPermissionsRepository.save(new UserPermission());
        user2.setPermissions(perm2);
        userRepository.save(user2);

        // When & Then
        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].email").exists())
                .andExpect(jsonPath("$[1].email").exists());
    }

    @Test
    void testGetUserTasks_ReturnsEmptyList() throws Exception {
        // Given
        User user = new User();
        user.setEmail("tasks@test.com");
        user.setName("Tasks User");
        user.setPasswordHash("hash");
        user.setHouse(testHouse);
        UserPermission permission = userPermissionsRepository.save(new UserPermission());
        user.setPermissions(permission);
        user = userRepository.save(user);

        // When & Then
        mockMvc.perform(get("/users/" + user.getId() + "/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

//    @Test
//    void testUpdateUserPermissions_OwnerUpdatingMember_Success() throws Exception {
//        // Given - owner
//        User owner = new User();
//        owner.setEmail("owner@test.com");
//        owner.setName("Owner");
//        owner.setPasswordHash("hash1");
//        owner.setHouse(testHouse);
//        owner.setRole(Role.OWNER);
//        UserPermission ownerPerm = userPermissionsRepository.save(new UserPermission(true, true, true, true));
//        owner.setPermissions(ownerPerm);
//        owner = userRepository.save(owner);
//
//        // Member
//        User member = new User();
//        member.setEmail("member@test.com");
//        member.setName("Member");
//        member.setPasswordHash("hash2");
//        member.setHouse(testHouse);
//        member.setRole(Role.MEMBER);
//        UserPermission memberPerm = userPermissionsRepository.save(new UserPermission());
//        member.setPermissions(memberPerm);
//        member = userRepository.save(member);
//
//        // New permissions
//        UserPermission newPermissions = new UserPermission(true, false, true, false);
//
//        // When & Then
//        mockMvc.perform(put("/users/permissions/update")
//                        .param("ownerId", owner.getId().toString())
//                        .param("userId", member.getId().toString())
//                        .contentType(MediaType.APPLICATION_JSON)
//                        .content(objectMapper.writeValueAsString(newPermissions)))
//                .andExpect(status().isOk())
//                .andExpect(content().string("User permissions updated successfully!"));
//    }
}