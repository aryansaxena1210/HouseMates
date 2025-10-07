package com.example.backend.controller;


import com.example.backend.model.user.User;
import com.example.backend.model.user.UserLoginRequest;
import com.example.backend.model.user.UserSignupRequest;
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


    @PostMapping("/signup")
    public boolean createUser(@RequestBody UserSignupRequest request) {
        // Check if user already exists
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent()) {
            throw new RuntimeException("User already exists with this email");
        }

        //check for all properties
        if(request.getEmail()==null || request.getName()==null || request.getPasswordHash()==null){
            throw new RuntimeException("all 3 fields are needed");
        }

        // Create and save new user
        User newUser = new User();

        newUser.setEmail(request.getEmail());
        newUser.setPasswordHash(request.getPasswordHash());
        newUser.setName(request.getName());

        userRepository.save(newUser);
        return true;
    }

    @PostMapping("/login")
    public User getUser(@RequestBody UserLoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmailAndPasswordHash(
                request.getEmail(), request.getPasswordHash()
        );

        return userOpt.orElseThrow(() -> new RuntimeException("Invalid credentials"));
    }


    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody UserSignupRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getPasswordHash() != null) {
            user.setPasswordHash(request.getPasswordHash());
        }

        return userRepository.save(user);
    }

    // DELETE USER
    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(id);
        return "User deleted successfully";
    }


}

