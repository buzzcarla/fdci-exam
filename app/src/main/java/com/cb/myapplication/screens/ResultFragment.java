package com.cb.myapplication.screens;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.cb.myapplication.R;
import com.cb.myapplication.databinding.FragmentResultBinding;
import com.cb.myapplication.viewmodels.AppViewModel;

import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

public class ResultFragment extends Fragment {


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        FragmentResultBinding binding = DataBindingUtil.inflate(
                inflater, R.layout.fragment_result, container, false);

        View view = binding.getRoot();

        AppViewModel appVM = new ViewModelProvider(requireActivity()).get(AppViewModel.class);
        binding.setViewModel(appVM);
        binding.setLifecycleOwner(requireActivity());

        return view;
    }
}