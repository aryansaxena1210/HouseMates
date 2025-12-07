package com.example.backend.test_controller;

import com.example.backend.controller.TaskController;
import com.example.backend.model.house.House;
import com.example.backend.model.task.Task;
import com.example.backend.model.task.TaskCreateRequest;
import com.example.backend.model.task.TaskStatusUpdateRequest;
import com.example.backend.model.task.TaskUpdateRequest;
import com.example.backend.model.user.User;
import com.example.backend.repository.HouseRepository;
import com.example.backend.repository.TaskRepository;
import com.example.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private HouseRepository houseRepository;

    @InjectMocks
    private TaskController taskController;

    private Task task;

    @BeforeEach
    void setup() {
        task = new Task();
        task.setId(1L);
        task.setTaskName("Clean");
        task.setComplete(false);
        task.setAssignedUsers(new ArrayList<>());
        task.setDueDate(LocalDate.now());
    }

    // CREATE
    @Test
    void testCreateTask_NoUserNoHouse() {
        TaskCreateRequest req = new TaskCreateRequest();
        req.setTaskName("Clean");
        req.setDueDate(LocalDate.now());
        req.setType("Chore");
        req.setUserId(0);
        req.setHouseId(0);

        when(taskRepository.save(any(Task.class))).thenReturn(task);

        Task created = taskController.createTask(req);

        assertEquals("Clean", created.getTaskName());
        assertFalse(created.isComplete());
    }

    @Test
    void testCreateTask_WithUser() {
        User user = new User();
        user.setId(10L);
        user.setTasks(new ArrayList<>());

        TaskCreateRequest req = new TaskCreateRequest();
        req.setTaskName("Clean");
        req.setUserId(10);
        req.setHouseId(0);

        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        Task created = taskController.createTask(req);

        assertEquals("Clean", created.getTaskName());
        verify(userRepository).findById(10L);
    }

    @Test
    void testCreateTask_WithHouse() {
        House house = new House();
        house.setId(5L);
        house.setTasks(new ArrayList<>());

        TaskCreateRequest req = new TaskCreateRequest();
        req.setTaskName("Clean");
        req.setUserId(0);
        req.setHouseId(5);

        when(houseRepository.findById(5L)).thenReturn(Optional.of(house));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        Task created = taskController.createTask(req);

        assertEquals("Clean", created.getTaskName());
        verify(houseRepository).findById(5L);
    }

    // READ ALL
    @Test
    void testGetAllTasks() {
        when(taskRepository.findAll()).thenReturn(List.of(task));

        List<Task> result = taskController.getAllTasks();

        assertEquals(1, result.size());
        assertEquals(task, result.get(0));
    }

    // READ BY ID
    @Test
    void testGetTaskById_Found() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        Task result = taskController.getTaskById(1L);
        assertEquals(task, result);
    }

    @Test
    void testGetTaskById_NotFound() {
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> taskController.getTaskById(1L));
    }

    // UPDATE TASK (PUT)
    @Test
    void testUpdateTask_AllFields() {
        TaskUpdateRequest req = new TaskUpdateRequest();
        req.setTaskName("Updated");
        req.setIsComplete(true);
        req.setDueDate(LocalDate.now().plusDays(2));
        req.setType("NewType");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        Task updated = taskController.updateTask(1L, req);

        assertEquals("Updated", updated.getTaskName());
        assertTrue(updated.isComplete());
    }

    @Test
    void testUpdateTask_NotFound() {
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> taskController.updateTask(1L, new TaskUpdateRequest()));
    }

    // UPDATE STATUS (PATCH)
    @Test
    void testUpdateTaskStatus() {
        TaskStatusUpdateRequest req = new TaskStatusUpdateRequest();
        req.setIsComplete(true);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        Task updated = taskController.updateTaskStatus(1L, req);

        assertTrue(updated.isComplete());
    }

    @Test
    void testUpdateTaskStatus_NotFound() {
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> taskController.updateTaskStatus(1L, new TaskStatusUpdateRequest()));
    }

    // ASSIGN USER
    @Test
    void testAssignUserToTask() {
        User user = new User();
        user.setId(10L);

        task.setAssignedUsers(new ArrayList<>());

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(userRepository.findById(10L)).thenReturn(Optional.of(user));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        Task result = taskController.assignUserToTask(1L, 10L);

        assertEquals(1, result.getAssignedUsers().size());
        assertEquals(user, result.getAssignedUsers().get(0));
    }

    @Test
    void testAssignUserToTask_TaskNotFound() {
        when(taskRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> taskController.assignUserToTask(1L, 10L));
    }

    @Test
    void testAssignUserToTask_UserNotFound() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(userRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> taskController.assignUserToTask(1L, 10L));
    }

    // DELETE
    @Test
    void testDeleteTask() {
        doNothing().when(taskRepository).deleteById(1L);
        taskController.deleteTask(1L);
        verify(taskRepository).deleteById(1L);
    }
}
