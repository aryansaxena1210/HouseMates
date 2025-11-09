

package com.example.androidexample.features.user.repository;

import com.example.androidexample.features.user.UserLoginRequest;
import com.example.androidexample.features.user.model.User;
import com.example.androidexample.features.user.model.UserRegisterRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface UserRepository {
    @POST("/users/login")
    Call<User> login(@Body UserLoginRequest user);

    @POST("/users/signup")
    Call<Boolean> register(@Body UserRegisterRequest user);
}
