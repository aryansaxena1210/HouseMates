package com.example.backend.model.user;

import com.example.backend.model.attachment.Attachment;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserSignupRequest{
    String name;

    @JsonProperty("password_hash")
    String passwordHash;
    String email;

    @JsonProperty("house_id")
    Long houseId;

    Attachment attachment;
}
