package com.example.androidexample.features.user.model;

import com.google.gson.annotations.SerializedName;

public class UserRegisterRequest {
    String name;
    String email;

    @SerializedName("password_hash")
    String passwordHash;

    @SerializedName("house_id")
    Long houseId;

    public UserRegisterRequest(String email, String passwordHash, String name, Long houseId){
        this.email = email;
        this.passwordHash = passwordHash;
        this.name = name;
        this.houseId = houseId;
    }
}
