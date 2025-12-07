package com.example.androidexample.features.house.api;

import com.example.androidexample.features.house.dto.HouseCreateRequest;
import com.example.androidexample.features.house.dto.HouseDto;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;


public interface HouseApiJava {
    @GET("/house")
    Call<List<HouseDto>> getAll();

    @GET("/house/{id}")
    Call<HouseDto> getById(@Path("id") long id);

    @POST("/house")
    Call<HouseDto> create(@Body HouseCreateRequest body);
}