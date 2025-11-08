package com.example.androidexample.features.house.api;

import com.example.androidexample.features.house.dto.HouseCreateRequest;
import com.example.androidexample.features.house.dto.HouseDto;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface HouseApiJava {
    @GET("/house")
    Call<List<HouseDto>> getAll();

    @POST("/house")
    Call<HouseDto> create(@Body HouseCreateRequest body);
}