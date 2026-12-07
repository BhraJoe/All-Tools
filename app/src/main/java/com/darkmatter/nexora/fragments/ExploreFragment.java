package com.darkmatter.nexora.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.darkmatter.nexora.R;
import com.darkmatter.nexora.databinding.FragmentMessageBinding;

public class ExploreFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        FragmentMessageBinding binding = FragmentMessageBinding.inflate(inflater, container, false);
        binding.messageIcon.setText("✦");
        binding.messageTitle.setText(R.string.explore_title);
        binding.messageDescription.setText("35 focused tools across PDF, Image, QR, Text, Security, Calculators and Productivity.");
        return binding.getRoot();
    }
}
