package com.pawflip.memorymatch.network;

import com.pawflip.memorymatch.network.model.ApiResponse;
import com.pawflip.memorymatch.network.model.AuthData;
import com.pawflip.memorymatch.network.model.GameResultData;
import com.pawflip.memorymatch.network.model.GameResultRequest;
import com.pawflip.memorymatch.network.model.LeaderboardData;
import com.pawflip.memorymatch.network.model.LoginRequest;
import com.pawflip.memorymatch.network.model.PlayerData;
import com.pawflip.memorymatch.network.model.RegisterRequest;
import com.pawflip.memorymatch.network.model.UpdateProfileRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Query;

/** PawFlip REST API (paths are relative to BuildConfig.API_BASE_URL). */
public interface PawFlipApi {

    @POST("auth/register")
    Call<ApiResponse<PlayerData>> register(@Body RegisterRequest request);

    @POST("auth/login")
    Call<ApiResponse<AuthData>> login(@Body LoginRequest request);

    /**
     * The token is passed explicitly so the local session can be cleared
     * immediately, without waiting for the request to be sent.
     */
    @POST("auth/logout")
    Call<ApiResponse<Void>> logout(@Header("Authorization") String authorization);

    @GET("players/me")
    Call<ApiResponse<PlayerData>> getProfile();

    @PATCH("players/me")
    Call<ApiResponse<PlayerData>> updateProfile(@Body UpdateProfileRequest request);

    @DELETE("players/me/stats")
    Call<ApiResponse<Void>> resetStats();

    @POST("games")
    Call<ApiResponse<GameResultData>> submitGame(@Body GameResultRequest request);

    @GET("leaderboard")
    Call<ApiResponse<LeaderboardData>> getLeaderboard(
            @Query("difficulty") String difficulty,
            @Query("limit") int limit
    );
}
