package com.cb.myapplication.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.cb.myapplication.enums.InputValidationError;
import com.cb.myapplication.models.Country;
import com.cb.myapplication.models.Result;
import com.cb.myapplication.repositories.CountryRepository;
import com.cb.myapplication.utils.SingleLiveEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class AppViewModel extends AndroidViewModel {

    private final ExecutorService _executorService = Executors.newSingleThreadExecutor();
    private final CountryRepository _repository = new CountryRepository();

    private final SingleLiveEvent<Map<String, List<Country>>> _mappedCountries;

    private String _activeRegion;
    private List<Country> _countriesInCurrentRegion;

    private Result _result;

    public AppViewModel(@NonNull Application application) {
        super(application);
        _mappedCountries = new SingleLiveEvent<>();
    }


    public void startFetchingCountries() {
        _executorService.execute(() -> {
            List<Country> result = _repository.getAllCountries();
            if (result == null) {
                // TODO handle error
            } else {
                 process(result);
            }
        });
    }

    public List<String> getCountryNamesInRegion(String region) {
        List<Country> countriesInRegion = _mappedCountries.getValue().get(region);
        _countriesInCurrentRegion = countriesInRegion;
        if (countriesInRegion == null) {
            return null;
        }

        // sort
        return countriesInRegion
                .stream()
                .map(item -> item.getName().getName())
                .sorted()
                .collect(Collectors.toList());

    }

    public SingleLiveEvent<Map<String, List<Country>>> getMappedCountries() {
        return _mappedCountries;
    }

    public Result getResult() {
        return _result;
    }

    public List<String> getRegions() {
        return new ArrayList<>(_mappedCountries.getValue().keySet());
    }

    public String getCapitalOfCountry(String countryName) {
        for (Country country : _countriesInCurrentRegion) {
            if (countryName.equals(country.getName().getName())) {
                try {
                    return country.getCapital().get(0);
                } catch (IndexOutOfBoundsException exception) {
                    return "";
                }
            }
        }

        return "";

    }

    public void submit(String name, String region, String country) {
        _result = new Result(name, region, country, getCapitalOfCountry(country));
    }

    public List<InputValidationError> validateInputs(String name, String region, String country) {
        List<InputValidationError> errors = new ArrayList<>();
        if (name == null || name.isEmpty()) {
            errors.add(InputValidationError.ERROR_NO_NAME);
        } else if (!name.matches("^[a-zA-Z ]*$")) { // has special chars
            errors.add(InputValidationError.ERROR_NAME_HAS_SPECIAL_CHARS);
        }

        if (region == null || region.isEmpty() || !getRegions().contains(region)) {
            errors.add(InputValidationError.ERROR_NO_REGION);
        }

        if (country == null || country.isEmpty()) {
            errors.add(InputValidationError.ERROR_NO_COUNTRY);
        } else if (!getCountryNamesInRegion(region).contains(country)) {
            errors.add(InputValidationError.ERROR_INVALID_COUNTRY);
        }

        return errors;
    }

    public void setActiveRegion(String activeRegion) {
        _activeRegion = activeRegion;
    }

    public String getLastSelectedRegion() {
        return _activeRegion;
    }

    private void process(List<Country> countries) {
        _mappedCountries.postValue(
                countries.stream()
                        .collect(Collectors.groupingBy(
                                Country::getRegion,
                                TreeMap::new,
                                Collectors.toList()
                        ))
        );
    }
}
