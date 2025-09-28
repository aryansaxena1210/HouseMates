package com.example.backend.model.user;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserSignupRequest{
    String name;
    String passwordHash;
    String email;
}
