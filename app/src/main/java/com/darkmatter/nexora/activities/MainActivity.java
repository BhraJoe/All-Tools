package com.darkmatter.nexora.activities;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.darkmatter.nexora.R;
import com.darkmatter.nexora.databinding.ActivityMainBinding;
import com.darkmatter.nexora.fragments.ExploreFragment;
import com.darkmatter.nexora.fragments.FavoritesFragment;
import com.darkmatter.nexora.fragments.HistoryFragment;
import com.darkmatter.nexora.fragments.HomeFragment;
import com.darkmatter.nexora.fragments.SettingsFragment;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {
    private static final String STATE_SELECTED_ITEM = "selected_item";
    private static final String PREFERENCES = "all_tools_preferences";
    private static final String KEY_DARK_THEME = "dark_theme";
    private ActivityMainBinding binding;
    private int selectedItemId = R.id.navigation_home;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        android.content.SharedPreferences preferences =
                getSharedPreferences(PREFERENCES, MODE_PRIVATE);
        if (preferences.contains(KEY_DARK_THEME)) {
            AppCompatDelegate.setDefaultNightMode(preferences.getBoolean(KEY_DARK_THEME, false)
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (savedInstanceState != null) {
            selectedItemId = savedInstanceState.getInt(STATE_SELECTED_ITEM, R.id.navigation_home);
        }

        binding.bottomNavigation.setSelectedItemId(selectedItemId);
        binding.bottomNavigation.setOnItemSelectedListener(this::onNavigationItemSelected);
        binding.bottomNavigation.setOnItemReselectedListener(item -> { });
        showScreen(selectedItemId);
    }

    private boolean onNavigationItemSelected(@NonNull android.view.MenuItem item) {
        selectedItemId = item.getItemId();
        showScreen(selectedItemId);
        return true;
    }

    private void showScreen(int itemId) {
        Fragment fragment;
        int titleId;
        if (itemId == R.id.navigation_explore) {
            fragment = new ExploreFragment();
            titleId = R.string.title_explore;
        } else if (itemId == R.id.navigation_favorites) {
            fragment = new FavoritesFragment();
            titleId = R.string.title_favorites;
        } else if (itemId == R.id.navigation_history) {
            fragment = new HistoryFragment();
            titleId = R.string.title_history;
        } else if (itemId == R.id.navigation_settings) {
            fragment = new SettingsFragment();
            titleId = R.string.title_settings;
        } else {
            selectedItemId = R.id.navigation_home;
            fragment = new HomeFragment();
            titleId = R.string.title_home;
        }

        binding.toolbar.setTitle(titleId);
        String tag = fragment.getClass().getName();
        androidx.fragment.app.FragmentManager manager = getSupportFragmentManager();
        Fragment existing = manager.findFragmentByTag(tag);
        Fragment target = existing == null ? fragment : existing;
        FragmentTransaction transaction = manager.beginTransaction();
        for (Fragment current : manager.getFragments()) {
            if (current.isAdded() && current != target) {
                transaction.hide(current);
            }
        }
        if (target.isAdded()) {
            transaction.show(target);
        } else {
            transaction.add(R.id.fragment_container, target, tag);
        }
        transaction.commit();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        outState.putInt(STATE_SELECTED_ITEM, selectedItemId);
        super.onSaveInstanceState(outState);
    }
}
