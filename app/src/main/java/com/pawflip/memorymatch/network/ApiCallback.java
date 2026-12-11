package com.pawflip.memorymatch.network;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.pawflip.memorymatch.network.model.ApiResponse;
import com.pawflip.memorymatch.utils.Constants;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Retrofit callback that unwraps the {success, message, data} envelope.
 * Runs on the main thread. Cancelled calls report nothing.
 * A 401 response means the session is no longer valid, so it is cleared.
 */
public abstract class ApiCallback<T> implements Callback<ApiResponse<T>> {

    private final Context appContext;

    protected ApiCallback(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public abstract void onSuccess(@Nullable T data, @Nullable String message);

    public abstract void onError(@NonNull ApiError error);

    @Override
    public final void onResponse(@NonNull Call<ApiResponse<T>> call,
                                 @NonNull Response<ApiResponse<T>> response) {

        if (call.isCanceled()) {
            return;
        }

        ApiResponse<T> body = response.body();

        if (response.isSuccessful() && body != null && body.isSuccess()) {
            onSuccess(body.getData(), body.getMessage());
            return;
        }

        ApiError error = ApiError.fromResponse(appContext, response);

        Log.w(Constants.TAG_NETWORK, call.request().url().encodedPath() + " -> " + error);

        if (error.isUnauthorized()) {
            SessionManager.getInstance(appContext).clearSession();
        }

        onError(error);
    }

    @Override
    public final void onFailure(@NonNull Call<ApiResponse<T>> call, @NonNull Throwable t) {

        if (call.isCanceled()) {
            return;
        }

        Log.w(Constants.TAG_NETWORK, call.request().url().encodedPath()
                + " failed: " + t.getMessage());

        onError(ApiError.network(appContext));
    }
}
