package com.example.igreenfeed.network;

import com.example.igreenfeed.model.LoginRequest;
import com.example.igreenfeed.model.LoginResponse;
import com.example.igreenfeed.model.UserProfile;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface ApiService {
    @POST("login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @GET("me")
    Call<UserProfile> getProfile(@Header("Authorization") String token);
}
