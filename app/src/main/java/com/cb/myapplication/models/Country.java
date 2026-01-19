package com.cb.myapplication.models;

import java.util.List;

public class Country {
    private Name name;
    private List<String> capital;
    private String region;

    public Name getName() {
        return name;
    }

    public List<String> getCapital() {
        return capital;
    }

    public String getRegion() {
        return region;
    }

    public class Name {
        private String common;

        public String getName() {
            return common;
        }
    }
}
