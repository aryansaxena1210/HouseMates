package com.example.backend.model.user;

import com.example.backend.model.attachment.Attachment;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserUpdateRequest {
    private String name;
    private String email;
    private String passwordHash;
    private UserRole role;
    private Attachment attachment;
}
