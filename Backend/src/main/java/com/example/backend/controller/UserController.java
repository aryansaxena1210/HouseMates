package com.example.backend.controller;

import com.example.backend.model.user.User;
import com.example.backend.model.user.UserLoginRequest;
import com.example.backend.model.user.UserSignupRequest;
import com.example.backend.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/signup")
    public boolean createUser(@RequestBody UserSignupRequest request) {
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent()) {
            throw new RuntimeException("User already exists with this email");
        }

        User newUser = new User();
        newUser.setEmail(request.getEmail());
        newUser.setPasswordHash(request.getPasswordHash());
        newUser.setName(request.getName());

        userRepository.save(newUser);
        return true;
    }

    @PostMapping("/login")
    public User loginUser(@RequestBody UserLoginRequest request) {
        return userRepository.findByEmailAndPasswordHash(
                request.getEmail(), request.getPasswordHash()
        ).orElseThrow(() -> new RuntimeException("Invalid credentials"));
    }

    // READ ALL
    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // READ by ID
    @GetMapping("/{id}")
    public User getUserById(@PathVariable Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // GET USER TASKS
    @GetMapping("/{id}/tasks")
    public List<com.example.backend.model.task.Task> getUserTasks(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getTasks();
    }
}
