package com.cb.myapplication.screens;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.cb.myapplication.R;
import com.cb.myapplication.databinding.FragmentInputBinding;
import com.cb.myapplication.enums.InputValidationError;
import com.cb.myapplication.viewmodels.AppViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class InputFragment extends Fragment {

    private FragmentInputBinding _binding;
    private AppViewModel _viewModel;
    private NavController _navController;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        _binding = FragmentInputBinding.inflate(inflater, container, false);
        return _binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        _viewModel = new ViewModelProvider(requireActivity()).get(AppViewModel.class);
        if (_viewModel.getMappedCountries().getValue() == null) {
            _viewModel.startFetchingCountries();
        } else {
            showLoadingState(false);
            // repopulate region and country adapters
            setupSelections();
            if (_viewModel.getLastSelectedRegion() != null) {
                setupAutoCompleteCountrySelections(_viewModel.getLastSelectedRegion());
            }
        }
        _navController = Navigation.findNavController(view);

        _binding.btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                hideAllErrors();

                _binding.textName.setText("");
                _binding.spinnerRegions.setSelection(0);
                _binding.autoCompleteCountries.setText("");

            }
        });

        _binding.btnSubmit.setOnClickListener(view1 -> {
            hideAllErrors();

            String name = _binding.textName.getText().toString();
            String region = _binding.spinnerRegions.getSelectedItem().toString();
            String country = _binding.autoCompleteCountries.getText().toString();
            List<InputValidationError> errors = _viewModel.validateInputs(
                    name,
                    region,
                    country
            );

            if (errors == null || errors.isEmpty()) {
                _viewModel.submit(name, region, country);
                _navController.navigate(R.id.action_inputFragment2_to_resultFragment2);
            } else {
                Drawable errorBackground = ContextCompat.getDrawable(requireContext(), R.drawable.error_border);
                int errorColor = ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark);
                for (InputValidationError error : errors) {
                    showError(error, errorBackground, errorColor);
                }
            }
        });

        _binding.textName.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_NEXT) {
                _binding.textName.clearFocus();
                _binding.spinnerRegions.performClick(); // open spinner
                return true;
            }
            return false;
        });

        _binding.autoCompleteCountries.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                _binding.autoCompleteCountries.showDropDown();
            }
        });
    }

    private void showError(InputValidationError error, Drawable errorBackground, int errorColor) {
        ErrorUiData uiData = getErrorUiData(error);

        uiData.errorView.setText(uiData.messageResId);
        uiData.errorView.setVisibility(View.VISIBLE);

        uiData.targetView.setBackground(errorBackground);
        uiData.labelView.setTextColor(errorColor);
    }

    private void hideAllErrors() {
        _binding.textErrorNoName.setVisibility(View.GONE);
        _binding.textErrorNoRegion.setVisibility(View.GONE);
        _binding.textErrorNoCountry.setVisibility(View.GONE);

        Drawable neutralBackground = ContextCompat.getDrawable(requireContext(), R.drawable.spinner_border);
        int neutralColor = ContextCompat.getColor(requireContext(), android.R.color.black);

        applyNormalState(_binding.textName, _binding.textNameLabel, neutralBackground, neutralColor);
        applyNormalState(_binding.spinnerRegions, _binding.textRegionLabel, neutralBackground, neutralColor);
        applyNormalState(_binding.autoCompleteCountries, _binding.textCountryLabel, neutralBackground, neutralColor);
    }

    private void applyNormalState(View target, TextView label, Drawable background, int labelColor) {
        target.setBackground(background);
        label.setTextColor(labelColor);
    }

    private ErrorUiData getErrorUiData(InputValidationError error) {
        return switch (error) {
            case ERROR_NO_NAME ->
                    new ErrorUiData(_binding.textErrorNoName, R.string.error_name, _binding.textName, _binding.textNameLabel);
            case ERROR_NAME_HAS_SPECIAL_CHARS ->
                    new ErrorUiData(_binding.textErrorNoName, R.string.error_name_special_chars, _binding.textName, _binding.textNameLabel);
            case ERROR_NO_REGION ->
                    new ErrorUiData(_binding.textErrorNoRegion, R.string.error_region, _binding.spinnerRegions, _binding.textRegionLabel);
            case ERROR_NO_COUNTRY ->
                    new ErrorUiData(_binding.textErrorNoCountry, R.string.error_country, _binding.autoCompleteCountries, _binding.textCountryLabel);
            case ERROR_INVALID_COUNTRY ->
                    new ErrorUiData(_binding.textErrorNoCountry, R.string.error_invalid_country, _binding.autoCompleteCountries, _binding.textCountryLabel);
        };
    }

    private void showLoadingState(Boolean shouldShow) {
        if (shouldShow) {
            _binding.layoutLoading.setVisibility(View.VISIBLE);
            _binding.layoutContent.setVisibility(View.GONE);
        } else {
            _binding.layoutLoading.setVisibility(View.GONE);
            _binding.layoutContent.setVisibility(View.VISIBLE);
        }
    }

    private void setupSelections() {
        List<String> regionItems = new ArrayList<>(_viewModel.getRegions());
        regionItems.add(0, getString(R.string.select_region));

        ArrayAdapter<String> adapterRegion = new ArrayAdapter<>(requireActivity(), android.R.layout.simple_spinner_dropdown_item, regionItems);
        _binding.spinnerRegions.setAdapter(adapterRegion);

        _binding.spinnerRegions.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                String region = adapterRegion.getItem(i);
                if (i == 0) {
                    // No selection
                    _viewModel.setActiveRegion(null);
                    setupAutoCompleteCountrySelections(null);
                } else if (!Objects.equals(region, _viewModel.getLastSelectedRegion())) {
                    // New selection
                    _viewModel.setActiveRegion(region);
                    setupAutoCompleteCountrySelections(region);
                    _binding.autoCompleteCountries.showDropDown();
                } // else do nothing
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private void setupAutoCompleteCountrySelections(String region) {
        _binding.autoCompleteCountries.setText("", false); // reset
        if (region == null) {
            ArrayAdapter<String> newAdapter = new ArrayAdapter<>(
                    requireContext(),
                    android.R.layout.simple_list_item_1,
                    new ArrayList<>() // empty
            );

            _binding.autoCompleteCountries.setAdapter(newAdapter);
        } else {
            _binding.autoCompleteCountries.requestFocus();

            List<String> countries = _viewModel.getCountryNamesInRegion(region);
            ArrayAdapter<String> adapterCountries = new ArrayAdapter<>(requireActivity(), android.R.layout.simple_spinner_dropdown_item, countries);
            _binding.autoCompleteCountries.setAdapter(adapterCountries);
            _binding.autoCompleteCountries.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                    _binding.autoCompleteCountries.clearFocus();
                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {

                }
            });
        }
    }


    @Override
    public void onResume() {
        super.onResume();
        _viewModel.getMappedCountries().observe(getViewLifecycleOwner(), stringListMap -> {
            showLoadingState(false);
            setupSelections();
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        _binding = null;
    }

    private record ErrorUiData(TextView errorView, int messageResId, View targetView,
                               TextView labelView) {
    }
}