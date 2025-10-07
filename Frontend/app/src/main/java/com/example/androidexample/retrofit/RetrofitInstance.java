package com.example.androidexample.retrofit;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitInstance {

    public static Retrofit retrofitInstance;

    public static Retrofit getInstance(){
        if(retrofitInstance!=null){
            return retrofitInstance;
        }
        else {
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl("http://coms-3090-038.class.las.iastate.edu:8080/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            retrofitInstance = retrofit;
            return retrofitInstance;
        }
    }

}
