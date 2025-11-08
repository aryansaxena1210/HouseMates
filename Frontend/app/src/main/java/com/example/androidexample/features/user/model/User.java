package com.example.androidexample.features.user.model;

import com.google.gson.annotations.SerializedName;

public class User {
    public int id;
    public String name;
    public String email;
    @SerializedName("password_hash")
    public String passwordHash;

    public HouseRef house;
    // OWNER/ADMIN/MEMBER
    public String role;

    public static class HouseRef {
        public long id;
        public String name;
        public String address;
        public Boolean greek;
    }

    public User(String email, String name, int id) {
        this.email = email;
        this.name = name;
        this.id = id;
    }

    public String getEmail() { return email; }
    public String getName() { return name; }
    public int getId() { return id; }
}

//User mockUser = new User();