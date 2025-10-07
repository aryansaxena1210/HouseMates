

package com.example.androidexample.user;

import com.google.gson.annotations.SerializedName;

public class UserLoginRequest {
    public String email;
    @SerializedName("password_hash")
    public String passwordHash;

    public UserLoginRequest(String email, String passwordHash){
        this.email = email;
        this.passwordHash = passwordHash;

    }
}
