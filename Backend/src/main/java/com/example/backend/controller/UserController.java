package com.example.backend.controller;


import com.example.backend.model.User;
import com.example.backend.model.UserLoginRequest;
import com.example.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    @PostMapping("/user/login")
    public User getUser(@RequestBody UserLoginRequest request){
        Optional<User> userOpt = userRepository.findByEmailAndPasswordHash(
                request.getEmail(), request.getPasswordHash()
            );

        return userOpt.orElseThrow(() -> new RuntimeException("Invalid credentials"));
    }

}

