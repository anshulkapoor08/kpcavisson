package com.example.todoapp;

import okhttp3.OkHttpClient;
import com.cavisson.rum.okhttp3.NvOKHttpInterceptor;
import com.cavisson.rum.okhttp3.NvOkHttpEventListener;

public class NetworkClient {
    private static OkHttpClient client;

    public static OkHttpClient getClient() {
        if (client == null) {
            // Build client with NetVision Interceptor and EventListener
            client = new OkHttpClient.Builder()
                    .addInterceptor(new NvOKHttpInterceptor())
                    .eventListener(new NvOkHttpEventListener())
                    .build();
        }
        return client;
    }
}