package com.cb.myapplication.http;

import com.cb.myapplication.models.Country;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private final String baseUrl = "https://restcountries.com/v3.1/";
    private static final ApiClient apiClient = new ApiClient();
    private final CoreApi coreService;

    private ApiClient() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(1, TimeUnit.MINUTES)
                .writeTimeout(1, TimeUnit.MINUTES)
                .readTimeout(1, TimeUnit.MINUTES)
                .addInterceptor(interceptor)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(baseUrl)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build();

        coreService = retrofit.create(CoreApi.class);
    }

    public static ApiClient getInstance() {
        return apiClient;
    }

    public Response<List<Country>> getAllCountries() throws IOException {
        Call<List<Country>> res = coreService.getAllCountries();
        return res.execute();
    }
}
