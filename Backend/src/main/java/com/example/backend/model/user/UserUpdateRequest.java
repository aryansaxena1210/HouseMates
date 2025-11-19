package com.example.backend.model.user;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserUpdateRequest {
    private String name;
    private String email;
    private String passwordHash;
    private UserRole role;
}
