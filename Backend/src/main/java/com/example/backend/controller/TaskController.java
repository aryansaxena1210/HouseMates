package com.example.backend.controller;

import com.example.backend.model.task.Task;
import com.example.backend.model.task.TaskCreateRequest;
import com.example.backend.model.task.TaskStatusUpdateRequest;
import com.example.backend.model.task.TaskUpdateRequest;
import com.example.backend.repository.TaskRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    private final TaskRepository taskRepository;

    public TaskController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // CREATE
    @PostMapping
    public Task createTask(@RequestBody TaskCreateRequest request) {
        Task task = new Task();
        task.setTaskName(request.getTaskName());
        task.setDueDate(request.getDueDate());
        task.setType(request.getType());
        task.setComplete(false); // new tasks default to incomplete
        return taskRepository.save(task);
    }

    // READ ALL
    @GetMapping
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    // READ by ID
    @GetMapping("/{id}")
    public Task getTaskById(@PathVariable Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
    }

    // UPDATE (full update)
    @PutMapping("/{id}")
    public Task updateTask(@PathVariable Long id, @RequestBody TaskUpdateRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (request.getTaskName() != null) task.setTaskName(request.getTaskName());
        if (request.getIsComplete() != null) task.setComplete(request.getIsComplete());
        if (request.getDueDate() != null) task.setDueDate(request.getDueDate());
        if (request.getType() != null) task.setType(request.getType());

        return taskRepository.save(task);
    }

    // UPDATE STATUS only
    @PatchMapping("/{id}/status")
    public Task updateTaskStatus(@PathVariable Long id, @RequestBody TaskStatusUpdateRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        task.setComplete(request.getIsComplete());
        return taskRepository.save(task);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public void deleteTask(@PathVariable Long id) {
        taskRepository.deleteById(id);
    }
}
