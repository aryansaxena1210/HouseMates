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
                    .baseUrl("https://47ae75d0-6eff-4905-ae70-0a48536d0128.mock.pstmn.io")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            retrofitInstance = retrofit;
            return retrofitInstance;
        }
    }

}
