package com.darkmatter.nexora.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.darkmatter.nexora.R;
import com.darkmatter.nexora.databinding.FragmentSettingsBinding;
import com.darkmatter.nexora.database.AppRepository;
import android.content.Intent;
import android.net.Uri;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import android.widget.Toast;

public class SettingsFragment extends Fragment {
    private static final String PREFERENCES = "all_tools_preferences";
    private static final String KEY_DARK_THEME = "dark_theme";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        FragmentSettingsBinding binding = FragmentSettingsBinding.inflate(inflater, container, false);
        boolean darkTheme = requireContext().getSharedPreferences(PREFERENCES, 0)
                .getBoolean(KEY_DARK_THEME, false);
        binding.darkThemeSwitch.setChecked(darkTheme);
        binding.darkThemeSwitch.setOnCheckedChangeListener((button, checked) -> {
            requireContext().getSharedPreferences(PREFERENCES, 0).edit()
                    .putBoolean(KEY_DARK_THEME, checked).apply();
            AppCompatDelegate.setDefaultNightMode(checked
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO);
        });
        binding.versionText.setText(getString(R.string.version_format,
                requireContext().getString(R.string.app_version)));
        AppRepository repository = new AppRepository(requireContext());
        binding.clearHistoryButton.setOnClickListener(v -> {
            repository.clearHistory();
            Toast.makeText(requireContext(), "Tool history cleared", Toast.LENGTH_SHORT).show();
        });
        binding.clearSearchButton.setOnClickListener(v -> {
            repository.clearSearchHistory();
            Toast.makeText(requireContext(), "Search history cleared", Toast.LENGTH_SHORT).show();
        });
        binding.shareAppButton.setOnClickListener(v -> {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT,
                    "Try All Tools – Smart Utility Hub by DarkMatter.");
            startActivity(Intent.createChooser(share, getString(R.string.share_app)));
        });
        binding.rateAppButton.setOnClickListener(v -> {
            Intent market = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=" + requireContext().getPackageName()));
            Intent fallback = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id="
                            + requireContext().getPackageName()));
            try {
                startActivity(market);
            } catch (Exception e) {
                startActivity(fallback);
            }
        });
        binding.privacyButton.setOnClickListener(v -> showPolicy(
                "Privacy Policy",
                "All Tools processes files and information on this device wherever possible. "
                + "No account is required. Tool files remain under the app or selected storage location."));
        binding.termsButton.setOnClickListener(v -> showPolicy(
                "Terms and Conditions",
                "All Tools provides utilities for personal use. Verify critical calculations and "
                + "preserve original files before processing."));
        return binding.getRoot();
    }

    private void showPolicy(String title, String message) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Close", null)
                .show();
    }
}
