package com.cb.myapplication.models;

public class Result {

    private final String name;
    private final String region;
    private final String country;
    private final String capital;

    public Result(String name, String region, String country, String capital) {
        this.name = name;
        this.region = region;
        this.country = country;
        this.capital = capital;
    }

    public String getName() {
        return name;
    }

    public String getRegion() {
        return region;
    }

    public String getCountry() {
        return country;
    }

    public String getCapital() {
        return capital;
    }
}
