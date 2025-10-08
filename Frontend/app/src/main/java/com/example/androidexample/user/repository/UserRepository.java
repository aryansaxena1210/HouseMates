

package com.example.androidexample.user.repository;

import com.example.androidexample.user.UserLoginRequest;
import com.example.androidexample.user.model.User;
import com.example.androidexample.user.model.UserRegisterRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface UserRepository {
    @POST("/user/login")
    Call<User> login(@Body UserLoginRequest user);

    @POST("user/signup")
    Call<Boolean> register(@Body UserRegisterRequest user);
}
