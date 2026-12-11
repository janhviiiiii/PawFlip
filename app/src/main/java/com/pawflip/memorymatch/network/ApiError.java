package com.pawflip.memorymatch.network;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.pawflip.memorymatch.R;
import com.pawflip.memorymatch.network.model.ApiResponse;

import java.util.Collections;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Response;

/** A failed API call: either no connection (statusCode 0) or an error response. */
public final class ApiError {

    public static final int NO_CONNECTION = 0;

    private final int statusCode;
    private final String message;
    private final Map<String, String> fieldErrors;

    private ApiError(int statusCode, String message, Map<String, String> fieldErrors) {
        this.statusCode = statusCode;
        this.message = message;
        this.fieldErrors = fieldErrors != null
                ? fieldErrors
                : Collections.<String, String>emptyMap();
    }

    static ApiError network(Context context) {

        int message = LocalNetworkPermission.isMissing(context)
                ? R.string.error_local_network_permission
                : R.string.error_no_connection;

        return new ApiError(NO_CONNECTION, context.getString(message), null);
    }

    static ApiError fromResponse(Context context, Response<?> response) {

        int code = response.code();
        ApiResponse<?> body = parseErrorBody(response.errorBody());

        String message = body != null && body.getMessage() != null
                ? body.getMessage()
                : null;

        Map<String, String> errors = body != null ? body.getErrors() : null;

        // "Validation failed" is generic; show the first field message instead
        if (errors != null && !errors.isEmpty()
                && (message == null || "Validation failed".equals(message))) {
            message = errors.values().iterator().next();
        }

        if (message == null) {
            message = context.getString(code >= 500
                    ? R.string.error_server
                    : R.string.error_unexpected);
        }

        return new ApiError(code, message, errors);
    }

    @Nullable
    private static ApiResponse<?> parseErrorBody(@Nullable ResponseBody errorBody) {

        if (errorBody == null) {
            return null;
        }

        try {
            return new Gson().fromJson(errorBody.charStream(), ApiResponse.class);
        } catch (JsonParseException | IllegalStateException e) {
            return null;
        } finally {
            errorBody.close();
        }
    }

    public int getStatusCode() {
        return statusCode;
    }

    @NonNull
    public String getMessage() {
        return message;
    }

    @Nullable
    public String getFieldError(String field) {
        return fieldErrors.get(field);
    }

    public boolean isNetworkError() {
        return statusCode == NO_CONNECTION;
    }

    public boolean isUnauthorized() {
        return statusCode == 401;
    }

    /** 4xx other than 401: the request itself is wrong and retrying will not help. */
    public boolean isClientError() {
        return statusCode >= 400 && statusCode < 500 && statusCode != 401;
    }

    @NonNull
    @Override
    public String toString() {
        return "ApiError{" + statusCode + ": " + message + "}";
    }
}
