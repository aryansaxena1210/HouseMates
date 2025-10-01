package com.example.backend.controller;


import com.example.backend.model.user.*;
import com.example.backend.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import javax.swing.text.html.Option;
import java.util.Optional;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        //inject the user repository only when the constructor is called
        this.userRepository = userRepository;
    }

    //Create
    @PostMapping("/signup")
    public boolean createUser(@RequestBody UserSignupRequest request) {
        // Check if user already exists
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent()) {
            throw new RuntimeException("User already exists with this email");
        }

        // Create and save new user
        User newUser = new User();
        newUser.setEmail(request.getEmail());
        newUser.setPasswordHash(request.getPasswordHash());
        newUser.setName(request.getName());

        userRepository.save(newUser);
        return true;
    }

    //Read
    @PostMapping("/login")
    public User getUser(@RequestBody UserLoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmailAndPasswordHash(
                request.getEmail(), request.getPasswordHash()
        );

        return userOpt.orElseThrow(() -> new RuntimeException("Invalid credentials"));
    }

    //Update
    @PutMapping("/update")
    public User updateUser(@RequestBody UserUpdateRequest request) {
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow(() -> new RuntimeException("Invalid credentials"));
        if (request.getName() != null) {user.setName(request.getName());}
        if (request.getPasswordHash() != null) {user.setPasswordHash(request.getPasswordHash());}
        if (request.getEmail() != null) {user.setEmail(request.getEmail());}

        userRepository.save(user);
        return user;
    }

    //Delete
    @DeleteMapping
    public void deleteUser(@RequestBody UserDeletionRequest request) {
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow(() -> new RuntimeException("Invalid credentials"));
        userRepository.deleteById(user.getId());
    }
}

