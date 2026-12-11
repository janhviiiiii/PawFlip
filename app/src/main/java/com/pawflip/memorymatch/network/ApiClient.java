package com.pawflip.memorymatch.network;

import android.content.Context;

import com.pawflip.memorymatch.BuildConfig;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Builds the single Retrofit instance used by the whole app. */
public final class ApiClient {

    private static final long TIMEOUT_SECONDS = 15L;

    private static volatile PawFlipApi api;

    private ApiClient() {
    }

    public static PawFlipApi getApi(Context context) {

        if (api == null) {
            synchronized (ApiClient.class) {
                if (api == null) {
                    api = createApi(context.getApplicationContext());
                }
            }
        }

        return api;
    }

    private static PawFlipApi createApi(Context appContext) {

        SessionManager sessionManager = SessionManager.getInstance(appContext);

        OkHttpClient.Builder httpClient = new OkHttpClient.Builder()
                .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .addInterceptor(chain -> {

                    // Attach the login token to every request when signed in
                    Request request = chain.request();
                    String token = sessionManager.getToken();

                    if (token != null && request.header("Authorization") == null) {
                        request = request.newBuilder()
                                .header("Authorization", "Bearer " + token)
                                .build();
                    }

                    return chain.proceed(request);
                });

        if (BuildConfig.DEBUG) {
            // BASIC logs method, URL and status only: never passwords or tokens
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BASIC);
            httpClient.addInterceptor(logging);
        }

        return new Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(httpClient.build())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(PawFlipApi.class);
    }
}
