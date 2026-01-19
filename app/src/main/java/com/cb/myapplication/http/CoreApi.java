package com.cb.myapplication.http;

import com.cb.myapplication.models.Country;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

public interface CoreApi {

    @GET("all?fields=name,region,capital")
    Call<List<Country>> getAllCountries();
}
