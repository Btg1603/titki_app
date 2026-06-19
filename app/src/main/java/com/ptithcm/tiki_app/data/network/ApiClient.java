// ═══════════════════════════════════════════════
// File: app/src/main/java/com/ptithcm/tiki_app/data/network/ApiClient.java
// ═══════════════════════════════════════════════
package com.ptithcm.tiki_app.data.network;

import android.text.TextUtils;
import com.ptithcm.tiki_app.BuildConfig;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class ApiClient {
    // Use BASE_URL from BuildConfig so it can be overridden per build variant or changed easily
    // BuildConfig.BASE_URL is defined in app/build.gradle as a buildConfigField
    private static String BASE_URL = null;
    private static Retrofit retrofit = null;
    private static TikiApiService service = null;
    private static String authToken = null;

    public static synchronized void setToken(String token) {
        authToken = token;
        // Rebuild Retrofit when token changes so the new interceptor takes effect
        retrofit = null;
        service = null;
    }

    public static synchronized void clearToken() {
        authToken = null;
        retrofit = null;
        service = null;
    }

    public static synchronized TikiApiService getService() {
        if (service == null) {
            service = getRetrofitInstance().create(TikiApiService.class);
        }
        return service;
    }

    private static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient.Builder httpClient = new OkHttpClient.Builder();
            httpClient.connectTimeout(10, TimeUnit.SECONDS);
            httpClient.readTimeout(30, TimeUnit.SECONDS);
            httpClient.writeTimeout(30, TimeUnit.SECONDS);
            httpClient.addInterceptor(logging);

            httpClient.addInterceptor(new Interceptor() {
                @Override
                public Response intercept(Chain chain) throws IOException {
                    Request original = chain.request();
                    Request.Builder requestBuilder = original.newBuilder();
                    
                    if (authToken != null && !authToken.isEmpty()) {
                        requestBuilder.header("Authorization", "Bearer " + authToken);
                    }
                    
                    Request request = requestBuilder.build();
                    return chain.proceed(request);
                }
            });

            // Read base URL from BuildConfig (set in app/build.gradle). Ensure it ends with '/'.
            if (BASE_URL == null) {
                String b = BuildConfig.BASE_URL == null ? "" : BuildConfig.BASE_URL;
                if (!b.endsWith("/")) b = b + "/";
                BASE_URL = b;
            }

            // Log the base URL for easier debugging of network issues
            com.ptithcm.tiki_app.utils.Logger.d("ApiClient", "Retrofit instance created with base URL: " + BASE_URL);

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(httpClient.build())
                    .build();
        }
        return retrofit;
    }
}
