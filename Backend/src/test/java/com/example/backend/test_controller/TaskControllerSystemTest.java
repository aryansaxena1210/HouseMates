package com.example.backend.test_controller;

import com.example.backend.model.house.House;
import com.example.backend.model.task.Task;
import com.example.backend.model.task.TaskCreateRequest;
import com.example.backend.model.task.TaskStatusUpdateRequest;
import com.example.backend.model.task.TaskUpdateRequest;
import com.example.backend.model.user.User;
import com.example.backend.model.user.Role;
import com.example.backend.model.user_permission.UserPermission;
import com.example.backend.repository.HouseRepository;
import com.example.backend.repository.TaskRepository;
import com.example.backend.repository.UserPermissionsRepository;
import com.example.backend.repository.UserRepository;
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

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TaskControllerSystemTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HouseRepository houseRepository;

    @Autowired
    private UserPermissionsRepository userPermissionsRepository;

    private House testHouse;
    private User testUser;

    @BeforeEach
    void setUp() {
        // Clean up database
        taskRepository.deleteAll();
        userRepository.deleteAll();
        houseRepository.deleteAll();
        userPermissionsRepository.deleteAll();

        // Create test house
        testHouse = new House();
        testHouse.setName("Test House");
        testHouse.setAddress("123 Test St");
        testHouse.setGreek(false);
        testHouse = houseRepository.save(testHouse);

        // Create test user
        testUser = new User();
        testUser.setEmail("testuser@test.com");
        testUser.setName("Test User");
        testUser.setPasswordHash("hash");
        testUser.setHouse(testHouse);
        testUser.setRole(Role.MEMBER);
        UserPermission permission = new UserPermission();
        permission = userPermissionsRepository.save(permission);
        testUser.setPermissions(permission);
        testUser = userRepository.save(testUser);
    }

    @Test
    void testCreateTask_WithUserAndHouse_Success() throws Exception {
        // Given
        TaskCreateRequest request = new TaskCreateRequest();
        request.setTaskName("Clean Kitchen");
        request.setDueDate(LocalDate.of(2025, 12, 15));
        request.setType("CLEANING");
        request.setUserId(testUser.getId());
        request.setHouseId(testHouse.getId());

        // When & Then
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskName").value("Clean Kitchen"))
                .andExpect(jsonPath("$.dueDate").value("2025-12-15"))
                .andExpect(jsonPath("$.type").value("CLEANING"))
                .andExpect(jsonPath("$.complete").value(false))
                .andExpect(jsonPath("$.assignedUsers[0].id").value(testUser.getId()));

        // Verify in database
        Task savedTask = taskRepository.findAll().get(0);
        assertThat(savedTask.getTaskName()).isEqualTo("Clean Kitchen");
        assertThat(savedTask.isComplete()).isFalse();
        assertThat(savedTask.getAssignedUsers()).hasSize(1);
        assertThat(savedTask.getAssignedUsers().get(0).getId()).isEqualTo(testUser.getId());
        assertThat(savedTask.getHouse().getId()).isEqualTo(testHouse.getId());
    }

    @Test
    void testCreateTask_WithoutUser_Success() throws Exception {
        // Given - no user assigned
        TaskCreateRequest request = new TaskCreateRequest();
        request.setTaskName("General Task");
        request.setDueDate(LocalDate.of(2025, 12, 20));
        request.setType("GENERAL");
        request.setUserId(0); // No user
        request.setHouseId(testHouse.getId());

        // When & Then
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskName").value("General Task"))
                .andExpect(jsonPath("$.assignedUsers").isEmpty());

        // Verify in database
        Task savedTask = taskRepository.findAll().get(0);
        assertThat(savedTask.getAssignedUsers()).isEmpty();
    }




    @Test
    void testGetAllTasks_ReturnsAllTasks() throws Exception {
        // Given - create multiple tasks
        Task task1 = new Task();
        task1.setTaskName("Task 1");
        task1.setDueDate(LocalDate.now());
        task1.setType("TYPE1");
        task1.setComplete(false);
        task1.setHouse(testHouse);
        taskRepository.save(task1);

        Task task2 = new Task();
        task2.setTaskName("Task 2");
        task2.setDueDate(LocalDate.now().plusDays(1));
        task2.setType("TYPE2");
        task2.setComplete(true);
        task2.setHouse(testHouse);
        taskRepository.save(task2);

        // When & Then
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].taskName").exists())
                .andExpect(jsonPath("$[1].taskName").exists());
    }

    @Test
    void testGetAllTasks_EmptyList() throws Exception {
        // When & Then
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void testGetTaskById_ExistingTask_ReturnsTask() throws Exception {
        // Given
        Task task = new Task();
        task.setTaskName("Test Task");
        task.setDueDate(LocalDate.of(2025, 12, 10));
        task.setType("TEST");
        task.setComplete(false);
        task.setHouse(testHouse);
        task = taskRepository.save(task);

        // When & Then
        mockMvc.perform(get("/tasks/" + task.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(task.getId()))
                .andExpect(jsonPath("$.taskName").value("Test Task"))
                .andExpect(jsonPath("$.type").value("TEST"))
                .andExpect(jsonPath("$.complete").value(false));
    }



    @Test
    void testUpdateTask_UpdateTaskName_Success() throws Exception {
        // Given
        Task task = new Task();
        task.setTaskName("Original Name");
        task.setDueDate(LocalDate.now());
        task.setType("TYPE1");
        task.setComplete(false);
        task.setHouse(testHouse);
        task = taskRepository.save(task);

        TaskUpdateRequest updateRequest = new TaskUpdateRequest();
        updateRequest.setTaskName("Updated Name");

        // When & Then
        mockMvc.perform(put("/tasks/" + task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskName").value("Updated Name"))
                .andExpect(jsonPath("$.type").value("TYPE1"));

        // Verify in database
        Task updatedTask = taskRepository.findById(task.getId()).orElseThrow();
        assertThat(updatedTask.getTaskName()).isEqualTo("Updated Name");
    }

    @Test
    void testUpdateTask_UpdateMultipleFields_Success() throws Exception {
        // Given
        Task task = new Task();
        task.setTaskName("Original");
        task.setDueDate(LocalDate.of(2025, 12, 1));
        task.setType("OLD");
        task.setComplete(false);
        task.setHouse(testHouse);
        task = taskRepository.save(task);

        TaskUpdateRequest updateRequest = new TaskUpdateRequest();
        updateRequest.setTaskName("New Name");
        updateRequest.setDueDate(LocalDate.of(2025, 12, 31));
        updateRequest.setType("NEW");
        updateRequest.setIsComplete(true);

        // When & Then
        mockMvc.perform(put("/tasks/" + task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskName").value("New Name"))
                .andExpect(jsonPath("$.dueDate").value("2025-12-31"))
                .andExpect(jsonPath("$.type").value("NEW"))
                .andExpect(jsonPath("$.complete").value(true));

        // Verify in database
        Task updatedTask = taskRepository.findById(task.getId()).orElseThrow();
        assertThat(updatedTask.getTaskName()).isEqualTo("New Name");
        assertThat(updatedTask.getDueDate()).isEqualTo(LocalDate.of(2025, 12, 31));
        assertThat(updatedTask.getType()).isEqualTo("NEW");
        assertThat(updatedTask.isComplete()).isTrue();
    }

    @Test
    void testUpdateTask_PartialUpdate_Success() throws Exception {
        // Given
        Task task = new Task();
        task.setTaskName("Task");
        task.setDueDate(LocalDate.of(2025, 12, 1));
        task.setType("TYPE");
        task.setComplete(false);
        task.setHouse(testHouse);
        task = taskRepository.save(task);

        // Only update task name
        TaskUpdateRequest updateRequest = new TaskUpdateRequest();
        updateRequest.setTaskName("Only Name Changed");

        // When & Then
        mockMvc.perform(put("/tasks/" + task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskName").value("Only Name Changed"))
                .andExpect(jsonPath("$.dueDate").value("2025-12-01"))
                .andExpect(jsonPath("$.type").value("TYPE"))
                .andExpect(jsonPath("$.complete").value(false));
    }



    @Test
    void testUpdateTaskStatus_MarkAsComplete_Success() throws Exception {
        // Given
        Task task = new Task();
        task.setTaskName("Incomplete Task");
        task.setDueDate(LocalDate.now());
        task.setType("TEST");
        task.setComplete(false);
        task.setHouse(testHouse);
        task = taskRepository.save(task);

        TaskStatusUpdateRequest statusRequest = new TaskStatusUpdateRequest();
        statusRequest.setIsComplete(true);

        // When & Then
        mockMvc.perform(patch("/tasks/" + task.getId() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complete").value(true))
                .andExpect(jsonPath("$.taskName").value("Incomplete Task"));

        // Verify in database
        Task updatedTask = taskRepository.findById(task.getId()).orElseThrow();
        assertThat(updatedTask.isComplete()).isTrue();
    }

    @Test
    void testUpdateTaskStatus_MarkAsIncomplete_Success() throws Exception {
        // Given
        Task task = new Task();
        task.setTaskName("Complete Task");
        task.setDueDate(LocalDate.now());
        task.setType("TEST");
        task.setComplete(true);
        task.setHouse(testHouse);
        task = taskRepository.save(task);

        TaskStatusUpdateRequest statusRequest = new TaskStatusUpdateRequest();
        statusRequest.setIsComplete(false);

        // When & Then
        mockMvc.perform(patch("/tasks/" + task.getId() + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(statusRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complete").value(false));

        // Verify in database
        Task updatedTask = taskRepository.findById(task.getId()).orElseThrow();
        assertThat(updatedTask.isComplete()).isFalse();
    }



    @Test
    void testAssignUserToTask_Success() throws Exception {
        // Given
        Task task = new Task();
        task.setTaskName("Unassigned Task");
        task.setDueDate(LocalDate.now());
        task.setType("TEST");
        task.setComplete(false);
        task.setHouse(testHouse);
        task = taskRepository.save(task);

        // When & Then
        mockMvc.perform(post("/tasks/" + task.getId() + "/assign/" + testUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedUsers.length()").value(1))
                .andExpect(jsonPath("$.assignedUsers[0].id").value(testUser.getId()));

        // Verify in database
        Task updatedTask = taskRepository.findById(task.getId()).orElseThrow();
        assertThat(updatedTask.getAssignedUsers()).hasSize(1);
        assertThat(updatedTask.getAssignedUsers().get(0).getId()).isEqualTo(testUser.getId());
    }

    @Test
    void testAssignUserToTask_MultipleUsers_Success() throws Exception {
        // Given
        Task task = new Task();
        task.setTaskName("Multi-User Task");
        task.setDueDate(LocalDate.now());
        task.setType("TEST");
        task.setComplete(false);
        task.setHouse(testHouse);
        task = taskRepository.save(task);

        // Create second user
        User user2 = new User();
        user2.setEmail("user2@test.com");
        user2.setName("User 2");
        user2.setPasswordHash("hash2");
        user2.setHouse(testHouse);
        user2.setRole(Role.MEMBER);
        UserPermission perm2 = userPermissionsRepository.save(new UserPermission());
        user2.setPermissions(perm2);
        user2 = userRepository.save(user2);

        // Assign first user
        mockMvc.perform(post("/tasks/" + task.getId() + "/assign/" + testUser.getId()))
                .andExpect(status().isOk());

        // Assign second user
        mockMvc.perform(post("/tasks/" + task.getId() + "/assign/" + user2.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedUsers.length()").value(2));

        // Verify in database
        Task updatedTask = taskRepository.findById(task.getId()).orElseThrow();
        assertThat(updatedTask.getAssignedUsers()).hasSize(2);
    }



    @Test
    void testDeleteTask_Success() throws Exception {
        // Given
        Task task = new Task();
        task.setTaskName("Task To Delete");
        task.setDueDate(LocalDate.now());
        task.setType("TEST");
        task.setComplete(false);
        task.setHouse(testHouse);
        task = taskRepository.save(task);

        Long taskId = task.getId();

        // When & Then
        mockMvc.perform(delete("/tasks/" + taskId))
                .andExpect(status().isOk());

        // Verify task is deleted
        assertThat(taskRepository.findById(taskId)).isEmpty();
    }

    @Test
    void testDeleteTask_WithAssignedUsers_Success() throws Exception {
        // Given
        Task task = new Task();
        task.setTaskName("Task with User");
        task.setDueDate(LocalDate.now());
        task.setType("TEST");
        task.setComplete(false);
        task.setHouse(testHouse);
        task.getAssignedUsers().add(testUser);
        task = taskRepository.save(task);

        Long taskId = task.getId();

        // When & Then
        mockMvc.perform(delete("/tasks/" + taskId))
                .andExpect(status().isOk());

        // Verify task is deleted
        assertThat(taskRepository.findById(taskId)).isEmpty();
    }

    @Test
    void testDeleteTask_NonExistentTask_Success() throws Exception {
        // When & Then - deleteById doesn't throw exception if ID doesn't exist
        mockMvc.perform(delete("/tasks/99999"))
                .andExpect(status().isOk());
    }


}