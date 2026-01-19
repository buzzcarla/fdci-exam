package com.cb.myapplication.repositories;

import com.cb.myapplication.http.ApiClient;
import com.cb.myapplication.models.Country;

import java.io.IOException;
import java.util.List;

import retrofit2.Response;

public class CountryRepository {
    public List<Country> getAllCountries() {
        try {
            Response<List<Country>> res = ApiClient.getInstance().getAllCountries();
            if (res.isSuccessful()) {
                return res.body();
            }
        } catch (IOException ignored) {}

        return null;
    }
}
